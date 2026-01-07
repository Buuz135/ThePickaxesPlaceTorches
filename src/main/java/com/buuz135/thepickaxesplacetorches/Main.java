package com.buuz135.thepickaxesplacetorches;



import com.buuz135.thepickaxesplacetorches.interaction.TorchInteraction;
import com.hypixel.hytale.server.core.modules.interaction.interaction.config.Interaction;
import com.hypixel.hytale.server.core.plugin.JavaPlugin;
import com.hypixel.hytale.server.core.plugin.JavaPluginInit;


import javax.annotation.Nonnull;


public class Main extends JavaPlugin {


    public Main(@Nonnull JavaPluginInit init) {
        super(init);
    }

    @Override
    protected void setup() {
        super.setup();
        this.getCodecRegistry(Interaction.CODEC).register("Buuz135_ThePickaxesPlaceTorches_PlaceInteraction", TorchInteraction.class, TorchInteraction.CODEC);
    }
    
}