package com.example.particleform.client;

import net.minecraft.block.BlockState;

public final class FormState {
    public static Form form = Form.SWARM;
    public static BlockState disguise = null;

    private FormState() {}

    public static boolean hidesPlayer() {
        return form != Form.HUMAN;
    }
}
