# Upstream provenance

Repository: https://github.com/tailscale/tailscale-android
Release: 1.104.5-t788384763-gd8673104f
Commit: d8673104f600c05b8c20b64d0e70951ed670236a

The imported release retains its original Git ancestry. Upstream workflows
were replaced by a foundation workflow with explicit permissions.
The VPN engine follows the upstream Android release
[1.104.7-tfb3b9b296-g226f029a3](https://github.com/tailscale/tailscale-android/releases/tag/1.104.7-tfb3b9b296-g226f029a3)
at commit `226f029a3ef5d0263dfb6cf4c79a243eec99ed86`. The release pins
Tailscale 1.104.7 and Go 1.27.4. ScaleRules also updates
`github.com/klauspost/compress` to 1.20.2 for
[GO-2026-6865](https://pkg.go.dev/vuln/GO-2026-6865).

For updates, merge a reviewed stable Android release and retain its matching
go.mod, go.sum and go.toolchain.rev together. Do not blindly run update-oss:
upstream's target tracks the development main branch.

Monitor https://tailscale.com/security-bulletins and releases in both
tailscale/tailscale-android and tailscale/tailscale.
Review platform/configuration impact, build, test, then publish a signed APK.

Automated monitoring, dependency coverage and review workflow:
[SECURITY-MONITORING.md](SECURITY-MONITORING.md).
