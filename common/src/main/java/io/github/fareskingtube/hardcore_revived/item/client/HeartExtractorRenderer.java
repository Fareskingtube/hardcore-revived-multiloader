package io.github.fareskingtube.hardcore_revived.item.client;

import io.github.fareskingtube.hardcore_revived.item.custom.HeartExtractorItem;
import software.bernie.geckolib.renderer.GeoItemRenderer;

public class HeartExtractorRenderer extends GeoItemRenderer<HeartExtractorItem> {
    public HeartExtractorRenderer() {
        super(new HeartExtractorModel());
    }
}
