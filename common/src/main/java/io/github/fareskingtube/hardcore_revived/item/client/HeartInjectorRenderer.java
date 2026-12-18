package io.github.fareskingtube.hardcore_revived.item.client;

import io.github.fareskingtube.hardcore_revived.item.custom.HeartInjectorItem;
import software.bernie.geckolib.renderer.GeoItemRenderer;

public class HeartInjectorRenderer extends GeoItemRenderer<HeartInjectorItem> {
    public HeartInjectorRenderer() {
        super(new HeartInjectorModel());
    }
}
