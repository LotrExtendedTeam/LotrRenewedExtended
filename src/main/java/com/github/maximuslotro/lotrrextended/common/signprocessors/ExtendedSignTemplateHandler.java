package com.github.maximuslotro.lotrrextended.common.signprocessors;

import java.util.Random;

import com.github.maximuslotro.lotrextended.mixins.net.minecraft.tileentity.MixinSignTileEntityAccessor;
import com.github.maximuslotro.lotrrextended.common.tileentity.ExtendedStoneTextSignTileEntity;

import net.minecraft.tileentity.SignTileEntity;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.text.ITextComponent;
import net.minecraft.util.text.StringTextComponent;

public class ExtendedSignTemplateHandler {
	/**
	 * Replaces {@code #}-prefixed placeholder lines on {@link SignTileEntity} and
	 * {@link ExtendedStoneTextSignTileEntity}.
	 *
	 * @param pRandom           random instance for randomized text substitution
	 * @param pBlockEntity      BlockEntity being processed
	 */
	public static void handleTileEntities(Random pRandom, TileEntity pBlockEntity) {
		if (pBlockEntity instanceof SignTileEntity) {
			ITextComponent[] messages = ((MixinSignTileEntityAccessor)pBlockEntity).getMessages();
			if(messages[0] instanceof StringTextComponent && !((StringTextComponent) messages[0]).equals(StringTextComponent.EMPTY)) {
				String contents = ((StringTextComponent) messages[0]).getContents();
				if(contents.startsWith("#")) {
					ExtendedSignTextList newLine = ExtendedSignTextProcessorManager.INSTANCE.get(contents.substring(1).trim());
					if(!newLine.equals(ExtendedSignTextList.EMPTY) && pRandom.nextInt(10000)<9999) {
						if(newLine.hasLines()) {
							ExtendedMessageEntryBasic fullLine = newLine.getLine(pRandom);
							messages[0] = new StringTextComponent(fullLine.getLine0());
							messages[1] = new StringTextComponent(fullLine.getLine1());
							messages[2] = new StringTextComponent(fullLine.getLine2());
							messages[3] = new StringTextComponent(fullLine.getLine3());
						}else {
							messages[0] = new StringTextComponent(newLine.getLine0(pRandom));
							messages[1] = new StringTextComponent(newLine.getLine1(pRandom));
							messages[2] = new StringTextComponent(newLine.getLine2(pRandom));
							messages[3] = new StringTextComponent(newLine.getLine3(pRandom));
						}
						((MixinSignTileEntityAccessor)pBlockEntity).setMessages(messages);
					}
				}
			}
		}else if (pBlockEntity instanceof ExtendedStoneTextSignTileEntity) {
			ITextComponent[] messages = ((ExtendedStoneTextSignTileEntity)pBlockEntity).getMessages();
			if(messages[0] instanceof StringTextComponent && !((StringTextComponent) messages[0]).equals(StringTextComponent.EMPTY)) {
				String contents = ((StringTextComponent) messages[0]).getContents();
				if(contents.startsWith("#")) {
					ExtendedSignTextList newLine = ExtendedSignTextProcessorManager.INSTANCE.get(contents.substring(1).trim());
					if(!newLine.equals(ExtendedSignTextList.EMPTY) && pRandom.nextInt(10000)<9999) {
						if(newLine.hasLines()) {
							ExtendedMessageEntryBasic fullLine = newLine.getLine(pRandom);
							messages[0] = new StringTextComponent(fullLine.getLine0());
							messages[1] = StringTextComponent.EMPTY;
							messages[2] = new StringTextComponent(fullLine.getLine1());
							messages[3] = StringTextComponent.EMPTY;
							messages[4] = new StringTextComponent(fullLine.getLine2());
							messages[5] = StringTextComponent.EMPTY;
							messages[6] = new StringTextComponent(fullLine.getLine3());
							messages[7] = StringTextComponent.EMPTY;
						}else {
							messages[0] = new StringTextComponent(newLine.getLine0(pRandom));
							messages[1] = StringTextComponent.EMPTY;
							messages[2] = new StringTextComponent(newLine.getLine1(pRandom));
							messages[3] = StringTextComponent.EMPTY;
							messages[4] = new StringTextComponent(newLine.getLine2(pRandom));
							messages[5] = StringTextComponent.EMPTY;
							messages[6] = new StringTextComponent(newLine.getLine3(pRandom));
							messages[7] = StringTextComponent.EMPTY;
						}
						((ExtendedStoneTextSignTileEntity)pBlockEntity).setMessages(messages);
					}
				}
			}
		}
	}
}
