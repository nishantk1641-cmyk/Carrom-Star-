# Carrom Star — Android source

Native Kotlin + Jetpack Compose offline carrom prototype.

## Build
Open this folder in Android Studio and run the `app` configuration. Package: `com.carromstar`; min SDK 24; target SDK 35.

## Included now
- Board UI, striker, 18 coins and queen
- Tap-to-position and drag/flick shooting
- Basic circle collision, wall bounce, friction and pocket detection
- Two local alternating players and score display
- Unity rewarded-ad config constants (SDK not included; ads disabled)
- Supabase SQL schema for profiles and match history with RLS

## Supabase
Run `supabase/schema.sql` in the SQL Editor after your database is online. This source bundle does not yet connect Android Auth, cloud leaderboard, matchmaking, or realtime sessions. Never place a Supabase secret/service-role key in an Android app; use a publishable key with RLS or a trusted Edge Function.

## Honest status
This is a playable offline foundation, not a finished commercial release. Freestyle/Trick Shot variants, AI opponent, queen-cover rule, online play, persistent cloud wallet, Unity SDK, and release signing remain to be implemented and tested on devices. Physics and UI are not yet QA-verified.
