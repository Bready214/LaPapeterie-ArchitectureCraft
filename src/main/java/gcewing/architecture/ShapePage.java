//------------------------------------------------------------------------------
//
//	 ArchitectureCraft - Pages for sawbench, etc.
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

public class ShapePage {

	public String title;
	public Shape[] shapes;
	
	public ShapePage(String title, Shape... shapes) {
		this.title = title;
		this.shapes = shapes;
	}
	
	public int size() {
		return shapes.length;
	}
	
	public Shape get(int i) {
		if (i >= 0 && i < shapes.length)
			return shapes[i];
		return null;
	}

}
