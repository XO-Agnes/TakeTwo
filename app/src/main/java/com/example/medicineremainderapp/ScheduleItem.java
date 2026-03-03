package com.example.medicineremainderapp;

public class ScheduleItem
{
    public String slot;
    public String time;
    public String medicine;
    public boolean taken;
    public boolean enabled;

    public ScheduleItem(String slot, String time, String medicine, boolean taken, boolean enabled)
    {
        this.slot = slot;
        this.time = time;
        this.medicine = medicine;
        this.taken = taken;
        this.enabled = enabled;
    }
}