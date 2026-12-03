// swift-tools-version: 5.9
import PackageDescription
let package = Package(
  name: "_features_library",
  platforms: [
    .iOS("15.0")
  ],
  products: [
    .library(
      name: "_features_library",
      type: .none,
      targets: ["_features_library"]
    )
  ],
  dependencies: [
  ],
  targets: [
    .target(
      name: "_features_library",
      dependencies: [
      ]
    )
  ]
)
