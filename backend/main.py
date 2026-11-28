from fastapi import FastAPI
from fastapi.middleware.cors import CORSMiddleware
from contextlib import asynccontextmanager

from app.routers import health, region, streaks, downloader, settings
from app.services.streak_worker import streak_keeper_service

@asynccontextmanager
async def lifespan(app: FastAPI):
    # Startup: Run background streak keeper
    print("[INIT] Starting Background Auto Streak Keeper 24/7 Service...")
    await streak_keeper_service.start()
    yield
    # Shutdown
    print("[SHUTDOWN] Stopping Background Streak Keeper Service...")
    await streak_keeper_service.stop()

app = FastAPI(
    title="TikTok Mod Cloud API",
    description="Backend API for TikTok Mod features: Auto Streak Keeper 24/7, Region Spoofer, No-Watermark Downloader",
    version="1.0.0",
    lifespan=lifespan
)

# CORS configuration for Frontend (Liquid Glass UI)
app.add_middleware(
    CORSMiddleware,
    allow_origins=["*"],
    allow_credentials=True,
    allow_methods=["*"],
    allow_headers=["*"],
)

# Include Routers with /api/v1 prefix
API_PREFIX = "/api/v1"
app.include_router(health.router, prefix=API_PREFIX)
app.include_router(region.router, prefix=API_PREFIX)
app.include_router(streaks.router, prefix=API_PREFIX)
app.include_router(downloader.router, prefix=API_PREFIX)
app.include_router(settings.router, prefix=API_PREFIX)

@app.get("/")
async def root():
    return {
        "app": "TikTok Mod Cloud API",
        "docs": "/docs",
        "health": f"{API_PREFIX}/health"
    }

if __name__ == "__main__":
    import uvicorn
    uvicorn.run("main:app", host="0.0.0.0", port=8000, reload=True)
