// Stages of the frame function 00131f08. In the binary they are all one function; the split is ours.
#pragma once
#include "menu_state.h"

struct FrameContext {
    float dt;                                   // s15
    XrTime time;                                // [sp+0xc0]
    PFN_xrGetActionStateBoolean getBoolean;
    PFN_xrGetActionStateFloat getFloat;         // local_c38
    PFN_xrLocateSpace locateSpace;              // local_c48
    bool open;                                  // menu open and allowed
    int oldSceneCount;                          // windows of the last frame
    // result of the pointer, for the PointerMessage
    int panel = -1;
    float x = 0.0f, y = 0.0f;
    float stickY = 0.0f;
    bool pressed = false;                       // trigger > 0.6
};

void stageReadControllers(FrameContext& f);     // 001325fc .. 00132eac
void stageControllerHands(float dt);            // 00132eac .. 00133310
void stageReadScene(FrameContext& f);           // 00133440 .. 00134698
void stageRequests(FrameContext& f);            // 001346f8 .. 00134a74
void stagePointAtPanels(FrameContext& f);       // 00134de0 .. 00136508, no panel is grabbed
void stageSceneGrab();                          // 001357e0 .. 001361f4
void stageReleasePanel();                       // 00134b00 .. 00135240
void stageMovePanel(FrameContext& f);           // 00135140 .. 00137300

Mat4 sceneGrabMatrix();                         // needs g_0018f648
