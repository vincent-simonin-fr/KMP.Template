// swift-tools-version: 5.9
import PackageDescription
let package = Package(
  name: "_features_music",
  platforms: [
    .iOS("15.0")
  ],
  products: [
    .library(
      name: "_features_music",
      type: .none,
      targets: ["_features_music"]
    )
  ],
  dependencies: [
  ],
  targets: [
    .target(
      name: "_features_music",
      dependencies: [
      ]
    )
  ]
)
