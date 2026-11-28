import asyncio
from datetime import datetime, timedelta
from typing import Dict, Any, List

# In-memory storage for streak sessions
STREAKS_DB: List[Dict[str, Any]] = [
    {
        "friend_id": "user_77491",
        "nickname": "alisa_cyber",
        "avatar": "https://images.unsplash.com/photo-1494790108377-be9c29b29330?w=150&auto=format&fit=crop&q=80",
        "streak_days": 142,
        "expires_in_hours": 7.4,
        "auto_keep": True,
        "last_ping_status": "success",
        "last_ping_at": datetime.utcnow() - timedelta(hours=14)
    },
    {
        "friend_id": "user_10294",
        "nickname": "max_skate",
        "avatar": "https://images.unsplash.com/photo-1535713875002-d1d0cf377fde?w=150&auto=format&fit=crop&q=80",
        "streak_days": 49,
        "expires_in_hours": 3.1,
        "auto_keep": True,
        "last_ping_status": "pending",
        "last_ping_at": datetime.utcnow() - timedelta(hours=20)
    },
    {
        "friend_id": "user_88321",
        "nickname": "neon_beats",
        "avatar": "https://images.unsplash.com/photo-1570295999919-56ceb5ecca61?w=150&auto=format&fit=crop&q=80",
        "streak_days": 18,
        "expires_in_hours": 19.8,
        "auto_keep": False,
        "last_ping_status": "none",
        "last_ping_at": None
    }
]

class StreakKeeperService:
    def __init__(self):
        self.is_running = False
        self._task = None

    async def start(self):
        self.is_running = True
        self._task = asyncio.create_task(self._worker_loop())

    async def stop(self):
        self.is_running = False
        if self._task:
            self._task.cancel()

    async def _worker_loop(self):
        while self.is_running:
            try:
                # Loop simulation: checks expiring streaks
                for item in STREAKS_DB:
                    if item["auto_keep"] and item["expires_in_hours"] < 6.0:
                        # Auto-send streak keeper ping/interaction
                        item["streak_days"] += 1
                        item["expires_in_hours"] = 24.0
                        item["last_ping_status"] = "success"
                        item["last_ping_at"] = datetime.utcnow()
                        print(f"[STREAK WORKER] Auto-ping sent for {item['nickname']} (Streak: {item['streak_days']}d)")
                await asyncio.sleep(60)
            except asyncio.CancelledError:
                break
            except Exception as e:
                print(f"[STREAK WORKER ERROR] {e}")
                await asyncio.sleep(10)

streak_keeper_service = StreakKeeperService()
