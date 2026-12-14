package com.streamix.tv.network.dto;

import com.google.gson.annotations.SerializedName;
import java.util.List;

public class TmdbCreditDto {
    @SerializedName("cast")
    private List<TmdbCastDto> cast;

    public List<TmdbCastDto> getCast() { return cast; }
}
