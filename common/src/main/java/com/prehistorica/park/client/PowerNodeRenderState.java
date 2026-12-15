package com.prehistorica.park.client;

import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.List;

/**
 * Extracted render state for Prehistorica Power Nodes (Fence Poles, Generators, Breaker Boxes).
 */
public class PowerNodeRenderState extends BlockEntityRenderState {
    public record WireDraw(
            Vec3 start,
            Vec3 end,
            float radius,
            int argb,
            float sag,
            int segments,
            boolean translucent,
            boolean fullBright
    ) {}

    public final List<WireDraw> wires = new ArrayList<>();
    public float gameTime = 0.0f;
}
