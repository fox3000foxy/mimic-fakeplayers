/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.client.gui.GuiGraphics
 *  net.minecraft.client.gui.components.Button
 *  net.minecraft.client.gui.components.EditBox
 *  net.minecraft.client.gui.components.events.GuiEventListener
 *  net.minecraft.client.gui.screens.Screen
 *  net.minecraft.network.chat.Component
 *  net.minecraft.network.protocol.common.custom.CustomPacketPayload
 *  net.neoforged.neoforge.network.PacketDistributor
 */
package com.jim.mimic.client.screen;

import com.jim.mimic.client.screen.MicrophoneSelectionScreen;
import com.jim.mimic.network.payload.ServerboundProximityRadiusPayload;
import com.jim.mimic.procedures.MicCapture2Procedure;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.neoforged.neoforge.network.PacketDistributor;

public class MicrophoneSettingsScreen
extends Screen {
    private static final int BAR_WIDTH = 300;
    private static final int BAR_HEIGHT = 24;
    private EditBox proximityRadiusInput;
    private Button applyRadiusButton;

    public MicrophoneSettingsScreen() {
        super((Component)Component.literal((String)"Voicechat Mic Setup"));
    }

    protected void init() {
        int left = this.width / 2 - 150;
        int top = this.height / 2 - 78;
        Button selected = Button.builder((Component)Component.literal((String)("Selected Mic: " + MicCapture2Procedure.getActiveMicName())), button -> {}).bounds(left, top, 300, 24).build();
        selected.active = false;
        this.addRenderableWidget((GuiEventListener)selected);
        this.addRenderableWidget((GuiEventListener)Button.builder((Component)Component.literal((String)"Select Microphone"), button -> this.minecraft.setScreen((Screen)new MicrophoneSelectionScreen(this))).bounds(left, top + 72, 300, 24).build());
        this.proximityRadiusInput = new EditBox(this.font, left, top + 140, 218, 24, (Component)Component.literal((String)"Voice Chat Proximity Range"));
        this.proximityRadiusInput.setMaxLength(2);
        this.proximityRadiusInput.setFilter(value -> value.isEmpty() || value.chars().allMatch(Character::isDigit));
        this.proximityRadiusInput.setHint((Component)Component.literal((String)"Loading..."));
        this.addRenderableWidget((GuiEventListener)this.proximityRadiusInput);
        this.applyRadiusButton = (Button)this.addRenderableWidget((GuiEventListener)Button.builder((Component)Component.literal((String)"Apply"), button -> this.applyRadius()).bounds(left + 300 - 76, top + 140, 76, 24).build());
        this.applyRadiusButton.active = false;
        PacketDistributor.sendToServer((CustomPacketPayload)new ServerboundProximityRadiusPayload(0), (CustomPacketPayload[])new CustomPacketPayload[0]);
    }

    public void setProximityRadius(int radius) {
        if (this.proximityRadiusInput != null) {
            this.proximityRadiusInput.setValue(Integer.toString(radius));
            this.applyRadiusButton.active = true;
        }
    }

    private void applyRadius() {
        try {
            int radius = Integer.parseInt(this.proximityRadiusInput.getValue());
            if (radius < 20 || radius > 50) {
                this.proximityRadiusInput.setTextColor(-43691);
                return;
            }
            this.proximityRadiusInput.setTextColor(-1);
            PacketDistributor.sendToServer((CustomPacketPayload)new ServerboundProximityRadiusPayload(radius), (CustomPacketPayload[])new CustomPacketPayload[0]);
        }
        catch (NumberFormatException ignored) {
            this.proximityRadiusInput.setTextColor(-43691);
        }
    }

    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        this.renderBackground(graphics, mouseX, mouseY, partialTick);
        super.render(graphics, mouseX, mouseY, partialTick);
        graphics.drawCenteredString(this.font, this.title, this.width / 2, this.height / 2 - 108, 0xFFFFFF);
        int left = this.width / 2 - 150;
        int top = this.height / 2 - 30;
        graphics.fill(left, top, left + 300, top + 24, -14671840);
        graphics.fill(left + 2, top + 2, left + 300 - 2, top + 24 - 2, -16250872);
        int meterWidth = (int)(296.0 * MicCapture2Procedure.getAudioLevel());
        int meterColor = (double)meterWidth > 251.6 ? -1618884 : -12336029;
        graphics.fill(left + 2, top + 2, left + 2 + meterWidth, top + 24 - 2, meterColor);
        graphics.drawCenteredString(this.font, "Microphone Level", this.width / 2, top + 8, -1);
        graphics.drawString(this.font, "Voice Chat Proximity Range", left, top + 58, -1);
        graphics.drawString(this.font, "Set this to what your voice chat proximity range is", left, top + 70, -5592406);
    }

    public boolean isPauseScreen() {
        return false;
    }
}
