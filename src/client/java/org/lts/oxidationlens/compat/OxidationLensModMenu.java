package org.lts.oxidationlens.compat;

import com.terraformersmc.modmenu.api.ConfigScreenFactory;
import com.terraformersmc.modmenu.api.ModMenuApi;
import org.lts.oxidationlens.gui.OxidationLensConfigScreen;

public final class OxidationLensModMenu implements ModMenuApi {
    @Override
    public ConfigScreenFactory<?> getModConfigScreenFactory() {
        return OxidationLensConfigScreen::new;
    }
}
