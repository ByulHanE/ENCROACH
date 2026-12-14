-- 사제 파이프 샷건 전용 상태 기계 (잠식 모드)
-- TaCZ 기본 상태 기계(v2)를 그대로 쓰고, 한 가지만 더함:
--   탄 2발이 다 들어 있을 때 R → 모드 쪽(LocalPlayerReloadMixin)이 장전 대신 "encroach_glance" 신호를 보냄
--   → 장전 없이 총을 한 번 들어 바라보는 동작(reload_full)만 재생 (TaCZ 윈체스터 1866 방식)
local default = require("tacz_default_state_machine_v2")
local STATIC_TRACK_LINE = default.STATIC_TRACK_LINE
local MAIN_TRACK = default.MAIN_TRACK
local main_track_states = default.main_track_states

local idle_state = setmetatable({}, {__index = main_track_states.idle})

function idle_state.transition(this, context, input)
    if (input == "encroach_glance") then
        context:runAnimation("reload_full", context:getTrack(STATIC_TRACK_LINE, MAIN_TRACK), false, PLAY_ONCE_STOP, 0.2)
        return this.main_track_states.idle
    end
    return main_track_states.idle.transition(this, context, input)
end

local M = setmetatable({
    main_track_states = setmetatable({
        idle = idle_state
    }, {__index = main_track_states})
}, {__index = default})

function M:initialize(context)
    default.initialize(self, context)
end

return M
