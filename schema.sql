create extension if not exists pgcrypto;
create table if not exists public.player_profiles(
 user_id uuid primary key references auth.users(id) on delete cascade,
 display_name text not null default 'Player',
 xp integer not null default 0 check(xp>=0),
 coins integer not null default 0 check(coins>=0),
 created_at timestamptz not null default now()
);
create table if not exists public.matches(
 id uuid primary key default gen_random_uuid(),
 player_one uuid not null references auth.users(id) on delete cascade,
 player_two uuid references auth.users(id) on delete set null,
 mode text not null check(mode in('classic','freestyle','trick_shot')),
 score_one integer not null default 0,
 score_two integer not null default 0,
 winner uuid references auth.users(id),
 status text not null default 'completed' check(status in('waiting','playing','completed','cancelled')),
 created_at timestamptz not null default now()
);
alter table public.player_profiles enable row level security;
alter table public.matches enable row level security;
create policy "Profiles public read" on public.player_profiles for select to anon,authenticated using(true);
create policy "Own profile insert" on public.player_profiles for insert to authenticated with check((select auth.uid())=user_id);
create policy "Own profile update" on public.player_profiles for update to authenticated using((select auth.uid())=user_id) with check((select auth.uid())=user_id);
create policy "Match history read" on public.matches for select to authenticated using((select auth.uid()) in(player_one,player_two) or status='completed');
create policy "Create own match" on public.matches for insert to authenticated with check((select auth.uid())=player_one);
create policy "Update participant match" on public.matches for update to authenticated using((select auth.uid()) in(player_one,player_two)) with check((select auth.uid()) in(player_one,player_two));
create index if not exists matches_created_idx on public.matches(created_at desc);
