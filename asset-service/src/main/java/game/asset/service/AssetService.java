package game.asset.service;

import game.asset.api.BalanceResponse;
import game.asset.api.SettleRequest;
import game.asset.api.SettleResponse;

public interface AssetService {
    BalanceResponse balance(Long userId);
    SettleResponse settle(SettleRequest request);
}