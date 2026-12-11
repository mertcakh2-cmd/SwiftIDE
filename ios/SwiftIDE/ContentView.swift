import SwiftUI

struct ContentView: View {
    @State private var selectedTab = 0

    var body: some View {
        TabView(selection: $selectedTab) {
            HomeView()
                .tabItem { Label("Home", systemImage: "house") }
                .tag(0)

            ProjectsView()
                .tabItem { Label("Projects", systemImage: "folder") }
                .tag(1)

            EditorView()
                .tabItem { Label("Editor", systemImage: "chevron.left.forwardslash.chevron.right") }
                .tag(2)
        }
        .tint(.green)
        .preferredColorScheme(.dark)
    }
}

private struct HomeView: View {
    var body: some View {
        NavigationStack {
            VStack(alignment: .leading, spacing: 18) {
                Image(systemName: "swift")
                    .font(.system(size: 54))
                    .foregroundStyle(.orange)
                Text("SwiftIDE").font(.largeTitle.bold())
                Text("An iOS development workspace.")
                    .foregroundStyle(.secondary)
                Label("SwiftUI project ready", systemImage: "checkmark.circle.fill")
                    .foregroundStyle(.green)
                Label("Editor and build tools can be added next", systemImage: "hammer")
                    .foregroundStyle(.secondary)
                Spacer()
            }
            .padding()
            .frame(maxWidth: .infinity, alignment: .leading)
            .navigationTitle("Welcome")
        }
    }
}

private struct ProjectsView: View {
    var body: some View {
        NavigationStack {
            ContentUnavailableView(
                "No Projects Yet",
                systemImage: "folder",
                description: Text("Your Swift projects will appear here.")
            )
            .navigationTitle("Projects")
        }
    }
}

private struct EditorView: View {
    @State private var source = "import SwiftUI\n\nstruct ExampleView: View {\n    var body: some View {\n        Text(\"Hello, SwiftIDE!\")\n    }\n}"

    var body: some View {
        NavigationStack {
            TextEditor(text: $source)
                .font(.system(.body, design: .monospaced))
                .scrollContentBackground(.hidden)
                .padding()
                .background(Color.black)
                .navigationTitle("Swift Editor")
        }
    }
}
