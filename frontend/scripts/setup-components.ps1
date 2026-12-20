$ErrorActionPreference = "Stop"

$components = @(
    "layout/main-layout",
    "modules/auth/login",
    "modules/dashboard",
    "modules/incidents/incident-list",
    "modules/incidents/incident-form",
    "modules/observations/observation-form"
)

foreach ($comp in $components) {
    $folder = "src/app/$comp"
    $name = ($comp -split "/")[-1]
    $className = ""
    foreach ($part in ($name -split "-")) {
        $className += $part.Substring(0,1).ToUpper() + $part.Substring(1)
    }
    $className += "Component"

    if (-not (Test-Path $folder)) {
        New-Item -ItemType Directory -Path $folder -Force | Out-Null
    }

    $tsContent = @"
import { Component } from '@angular/core';

@Component({
  selector: 'app-$name',
  standalone: true,
  imports: [],
  templateUrl: './$name.component.html',
    styleUrl: './$name.component.css'
})
export class $className {

}
"@
    Set-Content -Path "$folder/$name.component.ts" -Value $tsContent

    $htmlContent = "<p>$name works!</p>"
    Set-Content -Path "$folder/$name.component.html" -Value $htmlContent

    $cssContent = ""
    Set-Content -Path "$folder/$name.component.css" -Value $cssContent

    Write-Host "Created $className"
}
