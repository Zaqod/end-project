from fastapi import APIRouter
from app.models.schemas import HealthResponse, ServiceStatus

router = APIRouter(tags=["Health"])

@router.get("/health", response_model=HealthResponse)
async def check_health():
    return HealthResponse(
        status="online",
        version="1.0.0",
        services=ServiceStatus(
            streak_worker="running",
            region_spoofer="ready",
            downloader="ready"
        )
    )
