# R8 9.5.29 workaround for Kotlin 2.5.0 multi-file facade repackaging bug:
# Removing an intermediate facade class (e.g. SequencesKt__SequencesKt) caused
# R8 to repackage SequencesKt___SequencesJvmKt to the root package while keeping
# package-private SequencesKt__SequenceBuilderKt in kotlin.sequences, triggering
# IllegalAccessError on ART during startup.
-keeppackagenames kotlin.**,kotlinx.**
