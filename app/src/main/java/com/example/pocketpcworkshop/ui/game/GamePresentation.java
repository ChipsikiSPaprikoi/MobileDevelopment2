package com.example.pocketpcworkshop.ui.game;

import com.example.pocketpcworkshop.R;
import com.example.pocketpcworkshop.domain.game.GameError;
import java.text.NumberFormat;
import java.util.Locale;
public final class GamePresentation {
    private GamePresentation() { }
    public static String coins(long value) { return NumberFormat.getIntegerInstance(Locale.forLanguageTag("ru-RU")).format(value); }
    public static int error(GameError error) {
        switch (error) {
            case RECOGNITION_UNAVAILABLE: return R.string.market_recognition_unavailable;
            case RECOGNITION_UNCERTAIN: return R.string.market_recognition_uncertain;
            case NOT_ENOUGH_COINS: return R.string.game_not_enough_coins;
            case SIGN_IN_REQUIRED: return R.string.game_sign_in_required;
            case EMPTY_CATALOG: return R.string.game_empty_catalog;
            case COMPONENT_UNAVAILABLE: return R.string.assembly_component_unavailable;
            case RANK_LOCKED: return R.string.order_locked;
            case ORDER_UNAVAILABLE: return R.string.order_missing;
            case ORDER_COMPLETED: return R.string.order_already_completed;
            case BUILD_UNAVAILABLE: return R.string.order_build_unavailable;
            case ORDER_REQUIREMENTS: return R.string.order_invalid;
            case INCOMPATIBLE_BUILD: return R.string.assembly_incompatible;
            default: return R.string.game_storage_error;
        }
    }
}
