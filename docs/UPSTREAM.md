# Upstream provenance

Repository: https://github.com/tailscale/tailscale-android
Release: 1.104.7-tfb3b9b296-g226f029a3
Commit: 226f029a3ef5d0263dfb6cf4c79a243eec99ed86

ScaleRules retains its original Android import ancestry. The VPN engine and
Go toolchain use the dependencies from Android release
[1.106.4-t88274021a-g546ee14c9](https://github.com/tailscale/tailscale-android/releases/tag/1.106.4-t88274021a-g546ee14c9)
(commit `4c5748e93ac8d0f4710105d8ab0eca01053123f4`), which pins Tailscale
1.106.4 and Go 1.27.4. ScaleRules also updates `github.com/klauspost/compress`
to 1.20.2 for [GO-2026-6865](https://pkg.go.dev/vuln/GO-2026-6865).

For updates, merge a reviewed stable Android release and retain its matching
go.mod, go.sum and go.toolchain.rev together. Do not blindly run update-oss:
upstream's target tracks the development main branch.

Monitor https://tailscale.com/security-bulletins and releases in both
tailscale/tailscale-android and tailscale/tailscale.
Review platform/configuration impact, build, test, then publish a signed APK.

Automated monitoring, dependency coverage and review workflow:
[SECURITY-MONITORING.md](SECURITY-MONITORING.md).
