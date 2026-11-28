from fastapi import APIRouter, HTTPException
from datetime import datetime, timedelta
from app.models.schemas import (
    StreaksResponse,
    ToggleStreakRequest,
    ToggleStreakResponse,
    PingNowRequest,
    PingNowResponse,
    StreakFriend
)
from app.services.streak_worker import STREAKS_DB

router = APIRouter(prefix="/streaks", tags=["Auto Streak Keeper"])

@router.get("", response_model=StreaksResponse)
async def get_streaks():
    items = [StreakFriend(**item) for item in STREAKS_DB]
    return StreaksResponse(
        total_active_streaks=len(items),
        cloud_bot_enabled=True,
        items=items
    )

@router.post("/toggle", response_model=ToggleStreakResponse)
async def toggle_streak(payload: ToggleStreakRequest):
    found = None
    for item in STREAKS_DB:
        if item["friend_id"] == payload.friend_id:
            item["auto_keep"] = payload.auto_keep
            found = item
            break
            
    if not found:
        raise HTTPException(status_code=404, detail="Друг не найден в списке серий")
        
    next_ping = datetime.utcnow() + timedelta(hours=max(1.0, found["expires_in_hours"] - 2.0)) if payload.auto_keep else None
    
    return ToggleStreakResponse(
        success=True,
        friend_id=payload.friend_id,
        auto_keep=payload.auto_keep,
        next_scheduled_ping=next_ping
    )

@router.post("/ping-now", response_model=PingNowResponse)
async def ping_now(payload: PingNowRequest):
    found = None
    for item in STREAKS_DB:
        if item["friend_id"] == payload.friend_id:
            item["streak_days"] += 1
            item["expires_in_hours"] = 24.0
            item["last_ping_status"] = "success"
            item["last_ping_at"] = datetime.utcnow()
            found = item
            break
            
    if not found:
        raise HTTPException(status_code=404, detail="Друг не найден")
        
    return PingNowResponse(
        success=True,
        friend_id=payload.friend_id,
        streak_extended_to_days=found["streak_days"],
        new_expires_in_hours=24.0
    )
