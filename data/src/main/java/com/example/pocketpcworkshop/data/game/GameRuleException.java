package com.example.pocketpcworkshop.data.game;

import com.example.pocketpcworkshop.domain.game.GameError;
/** Internal transactional rejection. The enclosing Room transaction rolls back. */
final class GameRuleException extends RuntimeException {
    final GameError error;
    GameRuleException(GameError error) { this.error=error; }
}
