package nl.fabioshub.controllable_oritech_compatibility;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Environment(EnvType.CLIENT)
public class ControllerJetpackCompatClient implements ClientModInitializer {
    private static final Logger LOGGER = LoggerFactory.getLogger(Controllableoritechcompatibility.MOD_ID);
    
    @Override
    public void onInitializeClient() {
        LOGGER.info("Controllable-Oritech Compatibility client initialized successfully!");
        LOGGER.info("Controller support for Oritech jetpack is now active.");
    }
}