# Repair notes – v0.5.3

This iteration adds an initial vanilla-interaction executor and connects the build queue to the client tick loop.
It is intentionally conservative: only replaceable targets with an adjacent collidable support block are attempted.
The user must explicitly attest that the server permits automation. No custom packets or anti-cheat bypass are used.

This is not a verified release. A real Minecraft 1.21.11 + Fabric + Litematica test is still required.
