from fastapi import APIRouter
from app.models.schemas import ModSettings, UpdateSettingsResponse

router = APIRouter(prefix="/settings", tags=["Mod Settings"])

CURRENT_SETTINGS = ModSettings()

@router.get("", response_model=ModSettings)
async def get_settings():
    return CURRENT_SETTINGS

@router.put("", response_model=UpdateSettingsResponse)
async def update_settings(payload: ModSettings):
    global CURRENT_SETTINGS
    CURRENT_SETTINGS = payload
    return UpdateSettingsResponse(
        success=True,
        settings=CURRENT_SETTINGS
    )
