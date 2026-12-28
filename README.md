# BNBGamingLib Cleanroom Fix

Fixes BNBGamingLib / BNBGamingCore `FunctionReloadEvent.Post` not firing on Cleanroom `0.7.x` (where BNBGamingCore's ASM hook fails with `Unexpected instruction pattern` and skips posting the event), without duplicating the event on versions where the hook already works (e.g. Cleanroom `0.6.x`).
