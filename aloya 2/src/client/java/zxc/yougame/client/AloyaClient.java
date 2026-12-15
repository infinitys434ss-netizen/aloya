package zxc.yougame.client;

import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingContext;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.minecraft.client.KeyMapping;
import zxc.yougame.client.ui.AloyaScreen;

public class AloyaClient implements ClientModInitializer {
	@Override
	public void onInitializeClient() {
		KeyMapping open = new KeyMapping("key.aloya.gui", InputConstants.KEY_RSHIFT, KeyMapping.Category.MISC);
		KeyMappingHelper.registerKeyMapping(open, KeyMappingContext.IN_GAME);
		ClientTickEvents.END_CLIENT_TICK.register(mc -> {
			while (open.consumeClick()) {
				mc.gui.setScreen(new AloyaScreen());
			}
		});
	}
}
