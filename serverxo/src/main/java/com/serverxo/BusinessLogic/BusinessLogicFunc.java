package com.serverxo.BusinessLogic;

import com.serverxo.ServerSideNetwork.ServerRequest;
import com.serverxo.ServerSideNetwork.StatusCode;

@FunctionalInterface
public interface BusinessLogicFunc {
    StatusCode Perform(ServerRequest move);
}
