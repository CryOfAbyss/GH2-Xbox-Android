// SPDX-License-Identifier: LicenseRef-GDE-PolyForm-NC-1.0.0-plus-terms
// Guitar Dream Engine, https://github.com/mbracali/prj-gd-engine. See LICENSE and LICENSE-ADDITIONAL-TERMS.md.
// Modified by CryOfAbyssTEAM on 2027-01-01: nama tampil GH2, package com.cryofabyssteam.gh2xbox.
#pragma once

// Every name the program shows or stores, in one place, so a rename is a
// one-file change (docs/reuse_and_lessons.md, L16).
namespace app {

inline constexpr const char* kProgram = "gd02";
inline constexpr const char* kDisplayName = "GH2";
inline constexpr const char* kWindowTitle = "GH2";
inline constexpr const char* kAppId = "com.cryofabyssteam.gh2xbox";
// The save folder: SDL_GetPrefPath(kPrefOrg, kPrefApp).
inline constexpr const char* kPrefOrg = "gd-engine";
inline constexpr const char* kPrefApp = "gd02";

#ifdef GD02_VERSION
inline constexpr const char* kVersion = GD02_VERSION;
#else
inline constexpr const char* kVersion = "dev";
#endif

}  // namespace app
