package com.example.medicineremainderapp;

public class StatusItem
{
    public static final int TYPE_HEADER = 0;
    public static final int TYPE_SLOT = 1;

    public int type;
    public String title;
    public String slot;
    public String status;

    public StatusItem(int type, String title, String slot, String status)
    {
        this.type = type;
        this.title = title;
        this.slot = slot;
        this.status = status;
    }
}