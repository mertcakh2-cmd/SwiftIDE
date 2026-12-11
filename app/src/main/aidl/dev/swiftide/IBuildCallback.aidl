package dev.swiftide;
interface IBuildCallback {
    void onBuildLog(String line);
    void onBuildFinished(boolean success, String artifactPath);
}
