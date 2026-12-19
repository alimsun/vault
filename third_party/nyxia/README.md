# Nyxia virtualization core

The `Bcore`, `black-reflection`, and `compiler` modules are derived from
[ZaneHughRen/Nyxia](https://github.com/ZaneHughRen/Nyxia), revision
`3637526c653b3e88003bb51cc2e8e15a2be82501`, under the Apache License 2.0.
The upstream license is included in this directory.

Vault's integration keeps only the runtime modules. It disables the upstream
logcat capture and remote crash-log destination, and removes unrelated upstream
permission and hardware-feature declarations from the library manifest. It does
not enable device spoofing, VPN routing, or the upstream app's additional tools.
