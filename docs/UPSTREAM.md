# Upstream provenance

Repository: https://github.com/tailscale/tailscale-android
Release: 1.104.7-tfb3b9b296-g226f029a3
Commit: 226f029a3ef5d0263dfb6cf4c79a243eec99ed86

ScaleRules retains its original Android import ancestry. The VPN engine uses the dependencies from Android tag
[1.106.7-t6e0a772fa-gcadacfb78](https://github.com/tailscale/tailscale-android/releases/tag/1.106.7-t6e0a772fa-gcadacfb78)
(commit `cadacfb7853254c140c8d4f64d0b9876e0d5a24e`), which pins Tailscale
1.106.7. ScaleRules builds with Go 1.27.5 from the Tailscale Go fork
([pinned revision](https://github.com/tailscale/go/commit/b82362c376a92b06f470b87328cd7ba759e75604)) to pick up the Go security fixes.
ScaleRules also updates `github.com/klauspost/compress`
to 1.20.2 for [GO-2026-6865](https://pkg.go.dev/vuln/GO-2026-6865).

For updates, merge a reviewed stable Android release and retain its matching
go.mod, go.sum and go.toolchain.rev together. Do not blindly run update-oss:
upstream's target tracks the development main branch.

Monitor https://tailscale.com/security-bulletins and releases in both
tailscale/tailscale-android and tailscale/tailscale.
Review platform/configuration impact, build, test, then publish a signed APK.

Automated monitoring, dependency coverage and review workflow:
[SECURITY-MONITORING.md](SECURITY-MONITORING.md).
