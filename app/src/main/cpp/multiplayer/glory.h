#pragma once

#include <string>

struct Glory
{
    std::string szHost = "127.0.0.1";
    int iPort = 7777;
};

inline Glory GetGlory()
{
    Glory config;
    return config;
}
