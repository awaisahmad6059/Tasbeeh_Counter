# No reflection-based libraries are used.
# The app relies on AndroidX ViewBinding and a small ViewModel, so no keep rules
# are required beyond the default optimized ProGuard configuration.

# Keep line numbers for readable crash reports while still optimizing.
-keepattributes SourceFile,LineNumberTable
-renamesourcefileattribute SourceFile
