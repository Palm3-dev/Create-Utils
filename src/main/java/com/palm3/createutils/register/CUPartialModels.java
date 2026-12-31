package com.palm3.createutils.register;

import com.palm3.createutils.Helpers;
import dev.engine_room.flywheel.lib.model.baked.PartialModel;

public class CUPartialModels {

    public static final PartialModel BI_SCROLL_DIODE = PartialModel.of(Helpers.modRes("block/diodes/biscroll_indicator"));
    public static final PartialModel BI_SCROLL_DIODE_SMALL = PartialModel.of(Helpers.modRes("block/diodes/biscroll_indicator_small"));

    public static void init() {}
}
