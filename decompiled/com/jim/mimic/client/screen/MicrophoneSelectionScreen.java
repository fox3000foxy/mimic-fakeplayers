/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.client.gui.GuiGraphics
 *  net.minecraft.client.gui.components.Button
 *  net.minecraft.client.gui.components.events.GuiEventListener
 *  net.minecraft.client.gui.screens.Screen
 *  net.minecraft.network.chat.Component
 */
package com.jim.mimic.client.screen;

import com.jim.mimic.client.audio.MicrophoneConfig;
import com.jim.mimic.client.audio.MicrophoneDevices;
import com.jim.mimic.client.screen.MicrophoneSettingsScreen;
import com.jim.mimic.procedures.MicCapture2Procedure;
import java.io.IOException;
import java.util.List;
import javax.sound.sampled.Mixer;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

public class MicrophoneSelectionScreen
extends Screen {
    private static final int PAGE_SIZE = 7;
    private final Screen parent;
    private final List<Mixer.Info> inputs = MicrophoneDevices.availableInputs();
    private int page;

    public MicrophoneSelectionScreen(Screen parent) {
        super((Component)Component.literal((String)"Select Microphone"));
        this.parent = parent;
    }

    protected void init() {
        int start = this.page * 7;
        int end = Math.min(this.inputs.size(), start + 7);
        int left = this.width / 2 - 180;
        int top = 48;
        for (int index = start; index < end; ++index) {
            Mixer.Info info = this.inputs.get(index);
            this.addRenderableWidget((GuiEventListener)Button.builder((Component)Component.literal((String)info.getName()), button -> this.select(info)).bounds(left, top + (index - start) * 26, 360, 22).build());
        }
        if (this.page > 0) {
            this.addRenderableWidget((GuiEventListener)Button.builder((Component)Component.literal((String)"Previous"), button -> this.changePage(-1)).bounds(this.width / 2 - 154, this.height - 52, 100, 20).build());
        }
        if (end < this.inputs.size()) {
            this.addRenderableWidget((GuiEventListener)Button.builder((Component)Component.literal((String)"Next"), button -> this.changePage(1)).bounds(this.width / 2 + 54, this.height - 52, 100, 20).build());
        }
        this.addRenderableWidget((GuiEventListener)Button.builder((Component)Component.literal((String)"Back"), button -> this.minecraft.setScreen(this.parent)).bounds(this.width / 2 - 50, this.height - 28, 100, 20).build());
    }

    private void changePage(int direction) {
        this.page += direction;
        this.rebuildWidgets();
    }

    private void select(Mixer.Info info) {
        block2: {
            try {
                MicrophoneConfig.setSelectedMixerName(MicrophoneDevices.stableName(info));
                MicCapture2Procedure.restartCapture();
                this.minecraft.setScreen((Screen)new MicrophoneSettingsScreen());
            }
            catch (IOException error) {
                if (this.minecraft.player == null) break block2;
                this.minecraft.player.displayClientMessage((Component)Component.literal((String)("Could not save microphone selection: " + error.getMessage())), false);
            }
        }
    }

    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        this.renderBackground(graphics, mouseX, mouseY, partialTick);
        super.render(graphics, mouseX, mouseY, partialTick);
        graphics.drawCenteredString(this.font, this.title, this.width / 2, 20, 0xFFFFFF);
        if (this.inputs.isEmpty()) {
            graphics.drawCenteredString(this.font, "No compatible audio inputs were found.", this.width / 2, 70, -5592406);
        }
    }

    public boolean isPauseScreen() {
        return false;
    }
}
