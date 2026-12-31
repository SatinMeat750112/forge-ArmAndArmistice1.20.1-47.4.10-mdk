# Vehicle animations

Refreshed from saved M4 Sherman, Tiger H1 VAR2, Panzer IV F2 and Sdkfz234 Blockbench projects. Runtime uses forward_animation, reverse_animation, idle_animation. Puma source spelling foward_animation is normalized; driving and idle clips loop continuously. Original keyframes and timing retained. Empty idle clips have a one-second neutral loop. Bone targets verified against installed geometry. The older separate Tiger model is unchanged.

Drive state already uses synchronized signed speed to select forward/reverse/idle. No build or gameplay tests run.
