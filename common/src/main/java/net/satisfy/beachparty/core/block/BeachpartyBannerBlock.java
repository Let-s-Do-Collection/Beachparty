package net.satisfy.beachparty.core.block;

import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.contents.TranslatableContents;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.satisfy.foundation.banner.BannerSettings;
import net.satisfy.foundation.banner.CompletionistBannerBlock;

import java.util.List;

public class BeachpartyBannerBlock extends CompletionistBannerBlock {
    public BeachpartyBannerBlock(Properties properties, BannerSettings settings) {
        super(properties, settings);
    }

    @Override
    public void appendHoverText(ItemStack stack, Item.TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        super.appendHoverText(stack, context, tooltip, flag);
        String key = getSettings().tooltipPrefix() + ".thankyou_4";
        for (int i = 0; i < tooltip.size(); i++) {
            Component line = tooltip.get(i);
            if (line.getContents() instanceof TranslatableContents contents && contents.getKey().equals(key)) {
                tooltip.set(i, Component.translatable(key, getSettings().radius().getAsInt()).withStyle(line.getStyle()));
            }
        }
    }
}
