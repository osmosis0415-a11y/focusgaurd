# FocusGuard NEET PG v2.0

Browser study timer, topic planning, test logs (+4/-1), spaced recall, local records, optional camera and voice alerts.

## Launch
In GitHub Settings > Pages choose Deploy from a branch, main, /(root), Save. HTTPS is required for camera access. The app shell can work offline after caching; vision requires network access for external modules/models. No camera recordings are stored or transmitted by application code.

## Upstream
Proctor Vision 0.5.0 (MIT, Arpanoob): https://github.com/Arpanoob/proctor-vision — browser SDK loaded from esm.sh. StudyGuard AI (MIT, Sandeep749): https://github.com/Sandeep749/StudyGuard-AI — inspiration for alerts, pause/resume, local analytics; no Python code copied. Drowsiness and posture detection not yet implemented. Dependency/model license and security audit pending.

## Validation
JavaScript parses; live browser, camera accuracy, offline installation and SDK event handling require testing. Vision estimates observable behavior, not concentration. Camera failures fall back to timer-only mode. Tab monitoring is opt-in to allow external lecture sites.
