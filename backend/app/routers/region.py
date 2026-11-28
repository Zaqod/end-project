from fastapi import APIRouter
from app.models.schemas import (
    RegionPresetsResponse,
    RegionPreset,
    ApplyRegionRequest,
    ApplyRegionResponse,
    ActiveRegionInfo
)

router = APIRouter(prefix="/region", tags=["Region Spoofer"])

PRESETS = [
    RegionPreset(
        code="US",
        name="США",
        mcc="310",
        mnc="260",
        carrier="T-Mobile US",
        timezone="America/New_York",
        recommended_proxy_region="us-east"
    ),
    RegionPreset(
        code="KZ",
        name="Казахстан",
        mcc="401",
        mnc="01",
        carrier="Beeline KZ",
        timezone="Asia/Almaty",
        recommended_proxy_region="kz-ala"
    ),
    RegionPreset(
        code="DE",
        name="Германия",
        mcc="262",
        mnc="01",
        carrier="Telekom.de",
        timezone="Europe/Berlin",
        recommended_proxy_region="eu-central"
    ),
    RegionPreset(
        code="JP",
        name="Япония",
        mcc="440",
        mnc="20",
        carrier="SoftBank",
        timezone="Asia/Tokyo",
        recommended_proxy_region="ap-northeast"
    ),
    RegionPreset(
        code="GB",
        name="Великобритания",
        mcc="234",
        mnc="10",
        carrier="O2 UK",
        timezone="Europe/London",
        recommended_proxy_region="uk-lon"
    ),
    RegionPreset(
        code="TR",
        name="Турция",
        mcc="286",
        mnc="01",
        carrier="Turkcell",
        timezone="Europe/Istanbul",
        recommended_proxy_region="tr-ist"
    )
]

CURRENT_ACTIVE_REGION = {
    "country_code": "US",
    "mcc": "310",
    "mnc": "260",
    "carrier": "T-Mobile US",
    "timezone": "America/New_York"
}

@router.get("/presets", response_model=RegionPresetsResponse)
async def get_presets():
    return RegionPresetsResponse(presets=PRESETS)

@router.post("/apply", response_model=ApplyRegionResponse)
async def apply_region(payload: ApplyRegionRequest):
    CURRENT_ACTIVE_REGION.update({
        "country_code": payload.country_code,
        "mcc": payload.mcc,
        "mnc": payload.mnc,
        "carrier": payload.carrier or "Custom",
        "timezone": payload.timezone or "UTC"
    })
    
    return ApplyRegionResponse(
        success=True,
        active_region=ActiveRegionInfo(
            country_code=payload.country_code,
            mcc_mnc=f"{payload.mcc}{payload.mnc}",
            timezone=payload.timezone or "UTC"
        ),
        message=f"Регион {payload.country_code} ({payload.mcc}{payload.mnc}) успешно активирован. Заголовки SIM/MNC подменены."
    )
