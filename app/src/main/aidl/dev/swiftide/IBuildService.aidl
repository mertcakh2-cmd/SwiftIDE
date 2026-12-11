package dev.swiftide;
import dev.swiftide.IBuildCallback;
interface IBuildService {
    void submitBuild(String projectPath, String scheme, IBuildCallback callback);
    void cancelBuild(String buildId);
}
