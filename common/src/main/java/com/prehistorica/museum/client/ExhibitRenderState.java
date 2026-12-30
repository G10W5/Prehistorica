package com.prehistorica.museum.client;

import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.state.properties.AttachFace;

public class ExhibitRenderState extends BlockEntityRenderState {
    public String speciesId = "";
    public int poseIndex = 0;
    public Direction facing = Direction.NORTH;
    public AttachFace face = AttachFace.FLOOR;
    public String[] lines = new String[]{"", "", "", ""};
    public boolean hasCustomText = false;
}
