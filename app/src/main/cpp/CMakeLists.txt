cmake_minimum_required(VERSION 3.22.1)
project(brawlesp LANGUAGES CXX)

add_library(brawlesp SHARED native-lib.cpp)
target_compile_features(brawlesp PRIVATE cxx_std_17)
target_compile_options(brawlesp PRIVATE -Wall -Wextra -Wpedantic)

# OpenCV is optional. Supply an Android OpenCV SDK via OpenCV_DIR to enable it.
find_package(OpenCV QUIET COMPONENTS core imgproc)
if(OpenCV_FOUND)
    target_include_directories(brawlesp PRIVATE ${OpenCV_INCLUDE_DIRS})
    target_link_libraries(brawlesp PRIVATE ${OpenCV_LIBS})
    target_compile_definitions(brawlesp PRIVATE BRAWL_OVERLAY_HAS_OPENCV=1)
else()
    message(STATUS "OpenCV SDK not configured; building the synthetic test renderer")
endif()

find_library(android-log log REQUIRED)
target_link_libraries(brawlesp PRIVATE ${android-log})
