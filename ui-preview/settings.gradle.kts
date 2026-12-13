// Desktop preview harness for the Dev Mandir Compose UI. Run ./render.sh (builds from a copy in /tmp).
pluginManagement { repositories { gradlePluginPortal(); mavenCentral() } }
dependencyResolutionManagement { repositories { mavenCentral() } }
rootProject.name = "devmandir-ui-preview"
