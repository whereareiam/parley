# Security Policy

Parley sends chat messages to AI providers with the host's keys and lets agents read prepared folders, so a flaw that leaks a key, lets an agent read outside its sandbox, or sends one scope's history into another matters.

## Supported versions

Security fixes go into the next release built from `dev`. Only the latest release receives them; update to it before reporting.

## Reporting a vulnerability

Report vulnerabilities privately through [GitHub's private vulnerability reporting](https://github.com/whereareiam/parley/security/advisories/new). Do not open a public issue, pull request, or Discord message with the details.

Include:

- the Parley version and the host it runs in
- the settings and the messages that cause it, with keys left out
- steps to reproduce

You receive an answer on the report. The fix is released before the details are published, and the release notes name it as a security fix.
