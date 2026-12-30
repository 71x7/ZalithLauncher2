package com.movtery.petlib

/** 手动姿态，单位均为弧度 */
data class PetPose(
    val headPitch: Float = 0f,
    val abductLeft: Float = 0f,
    val abductRight: Float = 0f,
    val raiseLeft: Float = 0f,
    val raiseRight: Float = 0f
)
