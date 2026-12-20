# PowerShell startup script to run Angular with ESM support
$env:NODE_OPTIONS = '--experimental-require-module'
& npm run ng -- serve
