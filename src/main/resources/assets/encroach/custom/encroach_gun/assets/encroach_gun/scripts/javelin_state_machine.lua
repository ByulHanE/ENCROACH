-- FGM-148 재블린 전용 상태 기계 (잠식 모드)
-- TaCZ 기본 상태 기계(v2)를 그대로 쓰고, '공걸림(빈 총)' 부분만 3가지 모습으로 바꿈:
--   덮개 벗김   = 관에 미사일이 장전됨          → static_idle (앞 덮개 숨김)
--   앞 덮개 씌움 = 새 관을 끼웠지만 아직 안 벗김 → static_cap_on (사격 키를 누르면 TaCZ 장전 단계 = 'bolt' 동작으로 덮개를 벗김)
--   빈 관       = 쏘고 난 뒤                    → static_bolt_caught (앞뒤 덮개 · 미사일 숨김)
local default = require("tacz_default_state_machine_v2")
local STATIC_TRACK_LINE = default.STATIC_TRACK_LINE
local BOLT_CAUGHT_TRACK = default.BOLT_CAUGHT_TRACK

local function isNoAmmo(context)
    return (not context:hasBulletInBarrel()) and (context:getAmmoCount() <= 0)
end
local function isCapOn(context)
    return (not context:hasBulletInBarrel()) and (context:getAmmoCount() > 0)
end
local function wanted(context)
    if isNoAmmo(context) then return "jav_empty" end
    if isCapOn(context) then return "jav_cap_on" end
    return "jav_ready"
end

local cap_states = { ready = {}, cap_on = {}, empty = {} }

local function stopLook(context)
    context:stopAnimation(context:getTrack(STATIC_TRACK_LINE, BOLT_CAUGHT_TRACK))
end
local function go(this, input)
    if input == "jav_ready" then return this.cap_states.ready end
    if input == "jav_cap_on" then return this.cap_states.cap_on end
    if input == "jav_empty" then return this.cap_states.empty end
    return nil
end

-- 덮개 벗김 (장전됨)
function cap_states.ready.entry(this, context)
    this.cap_states.ready.update(this, context)
end
function cap_states.ready.update(this, context)
    local w = wanted(context)
    if w ~= "jav_ready" then context:trigger(w) end
end
function cap_states.ready.transition(this, context, input)
    return go(this, input)
end

-- 앞 덮개 씌움
function cap_states.cap_on.entry(this, context)
    context:runAnimation("static_cap_on", context:getTrack(STATIC_TRACK_LINE, BOLT_CAUGHT_TRACK), false, LOOP, 0)
end
function cap_states.cap_on.update(this, context)
    local w = wanted(context)
    if w ~= "jav_cap_on" then context:trigger(w) end
end
function cap_states.cap_on.transition(this, context, input)
    if input == "jav_ready" or input == "jav_empty" then
        stopLook(context)
        return go(this, input)
    end
    return nil
end

-- 빈 관
function cap_states.empty.entry(this, context)
    context:runAnimation("static_bolt_caught", context:getTrack(STATIC_TRACK_LINE, BOLT_CAUGHT_TRACK), false, LOOP, 0)
end
function cap_states.empty.update(this, context)
    local w = wanted(context)
    if w ~= "jav_empty" then context:trigger(w) end
end
function cap_states.empty.transition(this, context, input)
    if input == "jav_ready" or input == "jav_cap_on" then
        stopLook(context)
        return go(this, input)
    end
    return nil
end

local M = setmetatable({
    cap_states = cap_states
}, {__index = default})

function M:initialize(context)
    default.initialize(self, context)
end

function M:states()
    return {
        self.base_track_state,
        self.cap_states.ready,
        self.over_heat_states.normal,
        self.main_track_states.start,
        self.gun_kick_state,
        self.movement_track_states.idle,
        self.ADS_states.normal,
        self.slide_states.normal
    }
end

return M
