cmake_minimum_required(VERSION 3.22.1)
project(swiftide_native LANGUAGES C CXX)
add_library(swiftide_native SHARED native-lib.cpp)
target_compile_features(swiftide_native PRIVATE cxx_std_20)
