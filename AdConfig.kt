package com.carromstar
object AdConfig {
 const val UNITY_GAME_ID="800452634"
 const val UNITY_REWARDED_PLACEMENT="BP_Rewarded_Android"
 const val UNITY_TEST_MODE=true
 const val ADS_ENABLED=false
}
interface AdsManager { fun showRewarded(onReward:()->Unit,onUnavailable:()->Unit) }
class NoAdsManager:AdsManager { override fun showRewarded(onReward:()->Unit,onUnavailable:()->Unit)=onUnavailable() }
