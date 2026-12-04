$ErrorActionPreference = 'Stop'

$version = '3.9.9'
$expectedSha512 = '8beac8d11ef208f1e2a8df0682b9448a9a363d2ad13ca74af43705549e72e74c9378823bf689287801cbbfc2f6ea9596201d19ccacfdfb682ee8a2ff4c4418ba'
$distributionRoot = Join-Path $env:USERPROFILE '.m2\wrapper\dists'
$mavenHome = Join-Path $distributionRoot "apache-maven-$version"
$archive = Join-Path $env:TEMP "apache-maven-$version-bin.zip"
$distributionUrl = "https://archive.apache.org/dist/maven/maven-3/$version/binaries/apache-maven-$version-bin.zip"

New-Item -ItemType Directory -Path $distributionRoot -Force | Out-Null
Invoke-WebRequest -UseBasicParsing -Uri $distributionUrl -OutFile $archive

$actualSha512 = (Get-FileHash -LiteralPath $archive -Algorithm SHA512).Hash.ToLowerInvariant()
if ($actualSha512 -ne $expectedSha512) {
    throw 'The downloaded Maven archive failed its SHA-512 verification.'
}

Expand-Archive -LiteralPath $archive -DestinationPath $distributionRoot -Force
Remove-Item -LiteralPath $archive -Force

if (-not (Test-Path -LiteralPath (Join-Path $mavenHome 'bin\mvn.cmd'))) {
    throw 'Maven extraction did not produce the expected executable.'
}
