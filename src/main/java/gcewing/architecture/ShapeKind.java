//------------------------------------------------------------------------------
//
//	 ArchitectureCraft - Shape kinds
//
//------------------------------------------------------------------------------

package gcewing.architecture;

import net.minecraft.core.*;
import net.minecraft.world.phys.*;
import net.minecraft.world.level.*;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.state.*;
import net.minecraft.world.level.block.entity.*;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.player.*;
import net.minecraft.world.item.*;
import net.minecraft.resources.*;
import com.google.gson.*;
import java.io.*;
import gcewing.architecture.BaseModClient.*;

import java.util.*;
import static java.lang.Math.*;


import static net.minecraft.core.Direction.*;


//------------------------------------------------------------------------------

public abstract class ShapeKind {

	public Object[] profiles; // indexed by local face
	
	public Object profileForLocalFace(Shape shape, Direction face) {
		if (profiles != null)
			return profiles[face.ordinal()];
		else
			return null;
	}

	public double placementOffsetX() {
		return 0;
	}

	public abstract void renderShape(ShapeTE te,
		ITexture[] textures, IRenderTarget target, Trans3 t,
		boolean renderBase, boolean renderSecondary);
	
	public ItemStack newStack(Shape shape, BlockState materialState, int stackSize) {
		return ShapeItem.newStack(shape, materialState, stackSize);
	}
	
	public boolean orientOnPlacement(Player player, ShapeTE te,
		BlockPos npos, BlockState nstate, BlockEntity nte, Direction otherFace, Vector3 hit)
	{
		if (nte instanceof ShapeTE)
			return orientOnPlacement(player, te, (ShapeTE)nte, otherFace, hit);
		else
			return orientOnPlacement(player, te, null, otherFace, hit);
	}

	public boolean orientOnPlacement(Player player, ShapeTE te, ShapeTE nte, Direction otherFace,
		Vector3 hit)
	{
		//boolean debug = !te.getLevel().isClientSide;
		if (nte != null && !player.isShiftKeyDown()) {
			Object otherProfile = Profile.getProfileGlobal(nte.shape, nte.side, nte.turn, otherFace);
			if (otherProfile != null) {
				Direction thisFace = otherFace.getOpposite();
				for (int i = 0; i < 4; i++) {
					int turn = (nte.turn + i) & 3;
					Object thisProfile = Profile.getProfileGlobal(te.shape, nte.side, turn, thisFace);
					if (Profile.matches(thisProfile, otherProfile)) {
						//if (debug)
						//	System.out.printf("ShapeKind.orientOnPlacement: side %s turn %s\n", nte.side, turn);
						te.setSide(nte.side);
						te.setTurn(turn);
						te.setOffsetX(nte.getOffsetX());
						return true;
					}
				}
			}
		}
		return false;
	}
	
	public boolean canPlaceUpsideDown() {
		return true;
	}

	public double sideZoneSize() {
		return 1/4d;
	}
	
	public boolean highlightZones() {
		return false;
	}
	
	public void onChiselUse(ShapeTE te, Player player, Direction face, Vector3 hit) {
		Direction side = zoneHit(face, hit);
		//System.out.printf("ShapeKind.onChiselUse: face = %s, hit = %s, side = %s\n", face, hit, side);
		if (side != null)
			chiselUsedOnSide(te, player, side);
		else
			chiselUsedOnCentre(te, player);
	}
	
	public void chiselUsedOnSide(ShapeTE te, Player player, Direction side) {
		te.toggleConnectionGlobal(side);
	}

	public void chiselUsedOnCentre(ShapeTE te, Player player) {
		if (te.secondaryBlockState != null) {
			ItemStack stack = newSecondaryMaterialStack(te.secondaryBlockState);
			if (stack != null) {
				if (!player.getAbilities().instabuild)
					Block.popResource(te.getLevel(), te.getBlockPos(), stack);
				te.setSecondaryMaterial(null);
			}
		}
	}
	
	protected ItemStack newSecondaryMaterialStack(BlockState state) {
		if (acceptsCladding())
			return CladdingItem.newStack(state, 1);
		else
			return null;
	}

	public void onHammerUse(ShapeTE te, Player player, Direction face, Vector3 hit) {
		//System.out.printf("ShapeKind.onHammerUse\n");
		if (player.isShiftKeyDown())
			te.setSide((te.side + 1) % 6);
		else {
			double dx = te.getOffsetX();
			if (dx != 0) {
				dx = - dx;
				te.setOffsetX(dx);
			}
			if (dx >= 0)
				te.setTurn((te.turn + 1) % 4);
		}
		te.markBlockChanged();
	}
	
	public Direction zoneHit(Direction face, Vector3 hit) {
		double r = 0.5 - sideZoneSize();
		//System.out.printf("ShapeKind.zoneHit: hit = (%.3f,%.3f,%.3f) r = %.3f\n",
		//	hit.x, hit.y, hit.z, r);
		if (hit.x <= -r && face != WEST) return WEST;
		if (hit.x >=  r && face != EAST) return EAST;
		if (hit.y <= -r && face != DOWN) return DOWN;
		if (hit.y >=  r && face != UP) return UP;
		if (hit.z <= -r && face != NORTH) return NORTH;
		if (hit.z >=  r && face != SOUTH) return SOUTH;
		return null;
	}
	
	public boolean acceptsCladding() {
		return false;
	}
	
	public boolean isValidSecondaryMaterial(BlockState state) {
		return false;
	}
	
	public boolean secondaryDefaultsToBase() {
		return false;
	}
	
	public AABB getBounds(ShapeTE te, BlockGetter world, BlockPos pos, BlockState state,
		Object entity, Trans3 t)
	{
		List<AABB> list = new ArrayList<AABB>();
		addCollisionBoxesToList(te, world, pos, state, entity, t, list);
		return Utils.unionOfBoxes(list);
	}

	public void addCollisionBoxesToList(ShapeTE te, BlockGetter world, BlockPos pos, BlockState state,
		Object entity, Trans3 t, List list)
	{
		int mask = te.shape.occlusionMask;
		int param = mask & 0xff;
		double r, h;
		switch (mask & 0xff00) {
			case 0x000: // 2x2x2 cubelet bitmap
				for (int i = 0; i < 8; i++)
					if ((mask & (1 << i)) != 0) {
						Vector3 p = new Vector3(
							(i & 1) != 0 ? 0.5 : -0.5,
							(i & 4) != 0 ? 0.5 : -0.5,
							(i & 2) != 0 ? 0.5 : -0.5);
						addBox(Vector3.zero, p, t, list);
					}
					break;
			case 0x100: // Square, full size in Y
				r = param / 16.0;
				addBox(new Vector3(-r, -0.5, -r), new Vector3(r, 0.5, r), t, list);
				break;
			case 0x200: // Slab, full size in X and Y
				r = param / 32.0;
				addBox(new Vector3(-0.5, -0.5, -r), new Vector3(0.5, 0.5, r), t, list);
				break;
			case 0x300: // Slab in back corner
				r = ((param & 0xf) + 1) / 16.0; // width and length of slab
				h = ((param >> 4) + 1) / 16.0; // height of slab from bottom
				addBox(new Vector3(-0.5, -0.5, 0.5 - r), new Vector3(-0.5 + r, -0.5 + h, 0.5), t, list);
				break;
			case 0x400: // Slab at back
			case 0x500: // Slabs at back and right
				r = ((param & 0xf) + 1) / 16.0; // thickness of slab
				h = ((param >> 4) + 1) / 16.0; // height of slab from bottom
				addBox(new Vector3(-0.5, -0.5, 0.5 - r), new Vector3(0.5, -0.5 + h, 0.5), t, list);
				if ((mask & 0x100) != 0)
					addBox(new Vector3(-0.5, -0.5, -0.5), new Vector3(-0.5 + r, -0.5 + h, 0.5), t, list);
				break;
			default: // Full cube
				addBox(new Vector3(-0.5, -0.5, -0.5), new Vector3(0.5, 0.5, 0.5), t, list);
		}
	}

	protected void addBox(Vector3 p0, Vector3 p1, Trans3 t, List list) {
		//addBox(t.p(p0), t.p(p1), list);
		t.addBox(p0, p1, list);
	}
	
	//------------------------------------------------------------------------------
	
	public static Roof Roof = new Roof();

	public static class Roof extends ShapeKind {
	
//		static boolean debugPlacement = true;
	
		@Override
		public boolean acceptsCladding() {
			return true;
		}
		
		@Override
		public boolean secondaryDefaultsToBase() {
			return true;
		}
	
		public void renderShape(ShapeTE te,
			ITexture[] textures, IRenderTarget target, Trans3 t,
			boolean renderBase, boolean renderSecondary)
		{
			new RenderRoof(te, textures, t, target, renderBase, renderSecondary).render();
		}
	
//		@Override
//		public boolean orientOnPlacement(Player player, ShapeTE te, ShapeTE nte, Direction face,
//			Vector3 hit)
//		{
////			if (!te.getLevel().isClientSide)
////				System.out.printf("Roof.orientOnPlacement\n");
//			if (!player.isShiftKeyDown() && nte != null && nte.shape.kind instanceof Roof) {
//				Direction nlf = nte.localFace(face);
//				Profile np = profileForLocalFace(nte.shape, nlf);
//				Profile p = opposite(np);
//				Direction lf = localFaceForProfile(te.shape, p);
//				if (lf != null) {
//					int turn = Utils.turnToFace(lf, face.getOpposite());
//					if (debugPlacement && !te.getLevel().isClientSide) {
//						System.out.printf(
//							"Roof.orientOnPlacement: Aligning profile %s on local side %s of neighbour " +
//							"with profile %s on local side %s\n", np, nlf, p, lf);
//						System.out.printf("Roof.orientOnPlacement: Turning local side %s to face global direction %s\n",
//							lf, face.getOpposite());
//						System.out.printf("Roof.orientOnPlacement: side %s turn %s\n", nte.side, turn);
//					}
//					te.setSide(nte.side);
//					te.setTurn(turn);
//					return true;
//				}
//			}
//			return false;
//		}
		
		protected enum RoofProfile {None, Left, Right, Ridge, Valley};
		
		static {
			Profile.declareOpposite(RoofProfile.Left, RoofProfile.Right);
		}
		
//		protected RoofProfile opposite(RoofProfile p) {
//			switch (p) {
//				case Left: return RoofProfile.Right;
//				case Right: return RoofProfile.Left;
//			}
//			return p;
//		}
		
		@Override
		public Object profileForLocalFace(Shape shape, Direction face) {
			switch (shape) {
				case RoofTile:
				case RoofOverhang:
					switch (face) {
						case EAST: return RoofProfile.Left;
						case WEST: return RoofProfile.Right;
					}
					break;
				case RoofOuterCorner:
				case RoofOverhangOuterCorner:
					switch (face) {
						case SOUTH: return RoofProfile.Left;
						case WEST: return RoofProfile.Right;
					}
					break;
				case RoofInnerCorner:
				case RoofOverhangInnerCorner:
					switch (face) {
						case EAST: return RoofProfile.Left;
						case NORTH: return RoofProfile.Right;
					}
					break;
				case RoofRidge:
				case RoofSmartRidge:
				case RoofOverhangRidge:
					return RoofProfile.Ridge;
				case RoofValley:
				case RoofSmartValley:
				case RoofOverhangValley:
					return RoofProfile.Valley;
			}
			return RoofProfile.None;
		}
		
//		protected Direction localFaceForProfile(Shape shape, Profile p) {
//			switch (shape) {
//				case RoofTile:
//				case RoofOverhang:
//					switch (p) {
//						case Left: return EAST;
//						case Right: return WEST;
//					}
//					break;
//				case RoofOuterCorner:
//				case RoofOverhangOuterCorner:
//					switch (p) {
//						case Left: return SOUTH;
//						case Right: return WEST;
//					}
//					break;
//				case RoofInnerCorner:
//				case RoofOverhangInnerCorner:
//					switch (p) {
//						case Left: return EAST;
//						case Right: return NORTH;
//					}
//					break;
//				case RoofRidge:
//				case RoofOverhangRidge:
//					switch (p) {
//						case Ridge:
//							return EAST;
//					}
//					break;
//				case RoofValley:
//				case RoofOverhangValley:
//					switch (p) {
//						case Valley:
//							return EAST;
//					}
//					break;
//			}
//			return null;
//		}

	}
	
	//------------------------------------------------------------------------------
	
	public static Model Model(String name) {
		return new Model(name, null);
	}
	
	public static Model Model(String name, Object[] profiles) {
		return new Model(name, profiles);
	}
	
	public static class Model extends ShapeKind {
	
		protected String modelName;
		private IModel model;
		
		public Model(String name, Object[] profiles) {
			this.modelName = "shape/" + name + ".smeg";
			this.profiles = profiles;
		}
	
		@Override
		public boolean secondaryDefaultsToBase() {
			return true;
		}

		@Override
		public AABB getBounds(ShapeTE te, BlockGetter world, BlockPos pos, BlockState state,
			Object entity, Trans3 t)
		{
			return t.t(getModel().getBounds());
		}

		public void renderShape(ShapeTE te,
			ITexture[] textures, IRenderTarget target, Trans3 t,
			boolean renderBase, boolean renderSecondary)
		{
            IModel model = getModel();
            model.render(t, target, textures);
		}
		
		protected IModel getModel() {
			if (model == null)
				model = BaseModel.get(modelName);
			return model;
		}
		
		@Override
		public boolean acceptsCladding() {
			BaseModel model = (BaseModel)getModel();
			for (BaseModel.Face face : model.faces)
				if (face.texture >= 2)
					return true;
			return false;
		}
	
		@Override
		public void addCollisionBoxesToList(ShapeTE te, BlockGetter world, BlockPos pos, BlockState state,
			Object entity, Trans3 t, List list)
		{
			if (te.shape.occlusionMask == 0)
				getModel().addBoxesToList(t, list);
			else
				super.addCollisionBoxesToList(te, world, pos, state, entity, t, list);
		}
		
		@Override
		public double placementOffsetX() {
			List<AABB> list = new ArrayList<AABB>();
			getModel().addBoxesToList(Trans3.ident, list);
			AABB bounds = Utils.unionOfBoxes(list);
			if (Shape.debugPlacement) {
				for (AABB box : list)
					System.out.printf("ShapeKind.Model.placementOffsetX: %s\n", box);
				System.out.printf("ShapeKind.Model.placementOffsetX: bounds = %s\n", bounds);
			}
			return 0.5 * (1 - (bounds.maxX - bounds.minX));
		}

	}
	
	//------------------------------------------------------------------------------
	
	public static abstract class Window extends ShapeKind {
	
		public enum FrameKind {None, Plain, Corner};
	
		public Direction[] frameSides;
		public boolean[] frameAlways;
		public FrameKind[] frameKinds;
		public Direction[] frameOrientations;
		public Trans3[] frameTrans;
		
		@Override
		public boolean orientOnPlacement(Player player, ShapeTE te, ShapeTE nte, Direction otherFace,
			Vector3 hit)
		{
			int turn = -1;
			// If click is on side of a non-window block, orient perpendicular to it
			if (!player.isShiftKeyDown() && (nte == null || !(nte.shape.kind instanceof ShapeKind.Window))) {
				switch (otherFace) {
					case EAST:
					case WEST:
						turn = 0;
						break;
					case NORTH:
					case SOUTH:
						turn = 1;
						break;
				}
			}
			if (turn >= 0) {
				te.setSide(0);
				te.setTurn(turn);
				return true;
			}
			else
				return false;
		}

		public FrameKind frameKindForLocalSide(Direction side) {
			return frameKinds[side.ordinal()];
		}
		
		public Direction frameOrientationForLocalSide(Direction side) {
			return frameOrientations[side.ordinal()];
		}

		@Override
		public boolean canPlaceUpsideDown() {
			return false;
		}

		@Override
		public double sideZoneSize() {
			return 1/8d; // 3/32d;
		}
		
		@Override
		public boolean highlightZones() {
			return true;
		}

		public void renderShape(ShapeTE te,
			ITexture[] textures, IRenderTarget target, Trans3 t,
			boolean renderBase, boolean renderSecondary)
		{
			new RenderWindow(te, textures, t, target, renderBase, renderSecondary).render();
		}
		
//		@Override
//		public void chiselUsedOnCentre(ShapeTE te, Player player) {
//			if (te.secondaryBlockState != null) {
//				ItemStack stack = BaseUtils.blockStackWithState(te.secondaryBlockState, 1);
//				dropSecondaryMaterial(te, player, stack);
//			}
//		}

		@Override
		protected ItemStack newSecondaryMaterialStack(BlockState state) {
			return new ItemStack(state.getBlock(), 1);
		}
		
		@Override
		public boolean isValidSecondaryMaterial(BlockState state) {
			Block block = state.getBlock();
			return block == Blocks.GLASS_PANE || block instanceof StainedGlassPaneBlock;
		}
		
		@Override	
		public void addCollisionBoxesToList(ShapeTE te, BlockGetter world, BlockPos pos, BlockState state,
			Object entity, Trans3 t, List list)
		{
			final double r = 1/8d, s = 3/32d;
			double[] e = new double[4];
			addCentreBoxesToList(r, s, t, list);
			for (int i = 0; i <= 3; i++) {
				boolean frame = frameAlways[i] || !isConnectedGlobal(te, t.t(frameSides[i]));
				if (entity == null || frame) {
					Trans3 ts = t.t(frameTrans[i]);
					addFrameBoxesToList(i, r, s, ts, list);
				}
				e[i] = frame ? 0.5 - r : 0.5;
			}
			if (te.secondaryBlockState != null)
				addGlassBoxesToList(r, s, 1/32d, e, t, list);
		}
		
		protected void addCentreBoxesToList(double r, double s, Trans3 t, List list) {
		}

		protected void addFrameBoxesToList(int i, double r, double s, Trans3 ts, List list) {
			ts.addBox(-0.5, -0.5, -s, 0.5, -0.5 + r, s, list);
		}
		
		protected void addGlassBoxesToList(double r, double s, double w, double e[], Trans3 t, List list) {
			t.addBox(-e[3], -e[0], -w, e[1], e[2], w, list);
		}
		
		protected boolean isConnectedGlobal(ShapeTE te, Direction globalDir) {
			return getConnectedWindowGlobal(te, globalDir) != null;
		}

		public ShapeTE getConnectedWindowGlobal(ShapeTE te, Direction globalDir) {
			Direction thisLocalDir = te.localFace(globalDir);
			FrameKind thisFrameKind = frameKindForLocalSide(thisLocalDir);
			if (thisFrameKind != FrameKind.None) {
				Direction thisOrient = frameOrientationForLocalSide(thisLocalDir);
				ShapeTE nte = te.getConnectedNeighbourGlobal(globalDir);
				if (nte != null && nte.shape.kind instanceof Window) {
					Window otherKind = (Window)nte.shape.kind;
					Direction otherLocalDir = nte.localFace(globalDir.getOpposite());
					FrameKind otherFrameKind = otherKind.frameKindForLocalSide(otherLocalDir);
					if (otherFrameKind != FrameKind.None) {
						Direction otherOrient = otherKind.frameOrientationForLocalSide(otherLocalDir);
						if (framesMatch(thisFrameKind, otherFrameKind,
							te.globalFace(thisOrient), nte.globalFace(otherOrient)))
								return nte;
					}
				}
			}
			return null;
		}
		
		protected boolean framesMatch(FrameKind kind1, FrameKind kind2,
			Direction orient1, Direction orient2)
		{
			if (kind1 == kind2) {
				switch (kind1) {
					case Plain:
						return orient1.getAxis() == orient2.getAxis();
					default:
						return orient1 == orient2;
				}
			}
			return false;
		}

//		protected Direction getFrameOrientationGlobal(ShapeTE te, Direction globalDir) {
//			Trans3 t = te.localToGlobalRotation();
//			Direction localDir = t.it(globalDir);
//			return frameOrientations[localDir.ordinal()];
//		}
	
	}

	//------------------------------------------------------------------------------
	
	public static Cladding Cladding = new Cladding();

	public static class Cladding extends ShapeKind {
	
		public void renderShape(ShapeTE te,
			ITexture[] textures, IRenderTarget target, Trans3 t,
			boolean renderBase, boolean renderSecondary)
		{}
		
		public ItemStack newStack(Shape shape, BlockState materialState, int stackSize) {
			return CladdingItem.newStack(materialState, stackSize);
		}
	
	}
		
	//------------------------------------------------------------------------------
	
	public static Model Banister(String name) {
		return new Banister(name);
	}

	public static class Banister extends Model {
	
		public Banister(String modelName) {
			super(modelName, Profile.Generic.tbOffset);
		}
	
		public boolean orientOnPlacement(Player player, ShapeTE te,
			BlockPos npos, BlockState nstate, BlockEntity nte, Direction otherFace, Vector3 hit)
		{
			//System.out.printf("Banister.orientOnPlacement: nstate = %s\n", nstate);
			if (!player.isShiftKeyDown()) {
			    Block nblock = nstate.getBlock();
			    boolean placedOnStair = false;
			    int nside = -1; // Side that the neighbouring block is placed on
			    int nturn = -1; // Turn of the neighbouring block
				if ((nstate.getBlock() instanceof StairBlock) && (otherFace == UP || otherFace == DOWN)) {
				    placedOnStair = true;
				    nside = stairsSide(nstate);
				    nturn = Utils.turnToFace(SOUTH, stairsFacing(nstate));
				    if (nside == 1 && (nturn & 1) == 0)
				        nturn ^= 2;
				}
				else if (nblock instanceof ShapeBlock) {
				    if (nte instanceof ShapeTE) {
				        placedOnStair = true;
				        nside = ((ShapeTE)nte).side;
				        nturn = ((ShapeTE)nte).turn;
				    }
				}
				if (placedOnStair) {
					int side = otherFace.getOpposite().ordinal();
					if (side == nside) {
						Vector3 h = Trans3.sideTurn(side, 0).ip(hit);
						double offx = te.shape.offsetXForPlacementHit(side, nturn, hit);
						te.setSide(side);
						te.setTurn(nturn & 3);
						te.setOffsetX(offx);
						return true;
					}
				}
			}
			return super.orientOnPlacement(player, te, npos, nstate, nte, otherFace, hit);
		}
		
		private static Direction stairsFacing(BlockState state) {
			return state.getValue(StairBlock.FACING);
		}
		
		private static int stairsSide(BlockState state) {
			if (state.getValue(StairBlock.HALF) == net.minecraft.world.level.block.state.properties.Half.TOP)
				return 1;
			else
				return 0;
		}

		@Override
		public double placementOffsetX() {
			return 6/16d;
		}

	}

	//------------------------------------------------------------------------------

}
