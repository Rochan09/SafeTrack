$ErrorActionPreference = "Stop"

$commands = @(
  "ng g module core",
  "ng g module shared",
  "ng g module modules",
  "ng g c layout/navbar",
  "ng g c layout/sidebar",
  "ng g c layout/main-layout",
  "ng g c modules/dashboard",
  "ng g c modules/auth/login",
  "ng g c modules/incidents/incident-form",
  "ng g c modules/incidents/incident-list",
  "ng g c modules/observations/observation-form",
  "ng g interceptor core/interceptors/jwt",
  "ng g guard core/guards/auth",
  "ng g s core/services/incident",
  "ng g s core/services/dashboard",
  "ng g s core/services/observation"
)

foreach ($cmd in $commands) {
  Write-Host "Running: npx $cmd"
  $args = $cmd -split ' '
  & npx.cmd $args
}
