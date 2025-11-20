# Add project specific ProGuard rules here.
# You can find more samples at https://r8.googlesource.com/r8/+/main/compatibility-tool/sample-configs

# Regla para mantener intacta la clase Curso y que Firebase pueda usarla.
-keep class com.salas.lab12salas.Curso { *; }
-keepnames class com.salas.lab12salas.Curso
