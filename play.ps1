Set-Location $PSScriptRoot
if (!(Test-Path cert.pem) -or !(Test-Path key.pem)) {
  & 'C:\Program Files\Git\usr\bin\openssl.exe' req -x509 -newkey ec -pkeyopt ec_paramgen_curve:prime256v1 -nodes -keyout key.pem -out cert.pem -days 30 -subj '/CN=SignalDuel'
}
node server.js
