<?xml version="1.0" encoding="utf-8"?>
<androidx.constraintlayout.widget.ConstraintLayout xmlns:android="http://schemas.android.com/apk/res/android"
    xmlns:app="http://schemas.android.com/apk/res-auto"
    android:layout_width="match_parent"
    android:layout_height="match_parent"
    android:background="@drawable/loadingapp">

    <LinearLayout
        android:id="@+id/layout_nickname"
        android:layout_width="wrap_content"
        android:layout_height="@dimen/top_bar_height"
        android:layout_marginStart="@dimen/margin_screen_edge"
        android:layout_marginTop="@dimen/top_bar_margin_top"
        android:background="@drawable/pill_translucent_bg"
        android:gravity="center_vertical"
        android:orientation="horizontal"
        android:paddingStart="16dp"
        android:paddingEnd="8dp"
        app:layout_constraintStart_toStartOf="parent"
        app:layout_constraintTop_toTopOf="parent">
        <TextView
            android:id="@+id/tv_nickname"
            android:layout_width="wrap_content"
            android:layout_height="wrap_content"
            android:ellipsize="end"
            android:fontFamily="@font/montserrat_semibold"
            android:hint="@string/home_nickname_hint"
            android:maxWidth="160dp"
            android:singleLine="true"
            android:textColor="#FFFFFF"
            android:textColorHint="#CCCCCC"
            android:textSize="14sp" />
        <ImageButton
            android:id="@+id/btn_edit_nickname"
            android:layout_width="@dimen/top_bar_height"
            android:layout_height="@dimen/top_bar_height"
            android:background="?attr/selectableItemBackgroundBorderless"
            android:contentDescription="@string/desc_edit_nick"
            android:scaleType="centerInside"
            android:src="@drawable/ic_pencil_edit" />
    </LinearLayout>

    <LinearLayout
        android:id="@+id/btn_settings"
        android:layout_width="wrap_content"
        android:layout_height="@dimen/top_bar_height"
        android:layout_marginTop="@dimen/top_bar_margin_top"
        android:layout_marginEnd="@dimen/margin_screen_edge"
        android:background="@drawable/pill_translucent_bg"
        android:clickable="true"
        android:contentDescription="@string/desc_settings"
        android:focusable="true"
        android:gravity="center_vertical"
        android:orientation="horizontal"
        android:paddingStart="16dp"
        android:paddingEnd="16dp"
        app:layout_constraintEnd_toEndOf="parent"
        app:layout_constraintTop_toTopOf="parent">
        <ImageView
            android:layout_width="22dp"
            android:layout_height="22dp"
            android:layout_marginEnd="8dp"
            android:src="@drawable/ic_menu_gear" />
        <TextView
            android:layout_width="wrap_content"
            android:layout_height="wrap_content"
            android:fontFamily="@font/montserrat_bold"
            android:text="@string/home_menu"
            android:textColor="#FFFFFF"
            android:textSize="14sp" />
    </LinearLayout>

    <LinearLayout
        android:id="@+id/card_game_data"
        android:layout_width="wrap_content"
        android:layout_height="@dimen/top_bar_height"
        android:layout_marginStart="@dimen/margin_standard"
        android:layout_marginEnd="@dimen/margin_standard"
        android:background="@drawable/pill_translucent_bg"
        android:gravity="center"
        android:orientation="horizontal"
        android:paddingStart="16dp"
        android:paddingEnd="18dp"
        app:layout_constrainedWidth="true"
        app:layout_constraintWidth_max="@dimen/status_card_max_width"
        app:layout_constraintBottom_toBottomOf="@+id/layout_nickname"
        app:layout_constraintEnd_toStartOf="@+id/btn_settings"
        app:layout_constraintHorizontal_bias="0.5"
        app:layout_constraintStart_toEndOf="@+id/layout_nickname"
        app:layout_constraintTop_toTopOf="@+id/layout_nickname">
        <ImageView
            android:id="@+id/iv_status_icon"
            android:layout_width="@dimen/status_icon_size"
            android:layout_height="@dimen/status_icon_size"
            android:layout_marginEnd="8dp"
            android:src="@drawable/ic_data_complete" />
        <TextView
            android:id="@+id/tv_status_desc"
            android:layout_width="wrap_content"
            android:layout_height="wrap_content"
            android:ellipsize="end"
            android:fontFamily="@font/montserrat_semibold"
            android:singleLine="true"
            android:text="@string/home_data_complete"
            android:textColor="#FFFFFF"
            android:textSize="13sp" />
    </LinearLayout>

    <Button
        android:id="@+id/btn_download_data"
        android:layout_width="wrap_content"
        android:layout_height="@dimen/download_btn_height"
        android:layout_marginTop="8dp"
        android:background="@drawable/btn_download_green_selector"
        android:fontFamily="@font/montserrat_bold"
        android:paddingStart="16dp"
        android:paddingEnd="16dp"
        android:text="@string/home_download_prompt"
        android:textColor="@color/btn_download_text_dark"
        android:textSize="12sp"
        android:visibility="gone"
        app:layout_constraintEnd_toEndOf="@+id/card_game_data"
        app:layout_constraintStart_toStartOf="@+id/card_game_data"
        app:layout_constraintTop_toBottomOf="@+id/card_game_data" />

    <LinearLayout
        android:id="@+id/layout_social_rail"
        android:layout_width="wrap_content"
        android:layout_height="wrap_content"
        android:layout_marginStart="@dimen/margin_screen_edge"
        android:layout_marginBottom="90dp"
        android:gravity="center"
        android:orientation="vertical"
        app:layout_constraintBottom_toBottomOf="parent"
        app:layout_constraintStart_toStartOf="parent"
        app:layout_constraintTop_toTopOf="parent">
        <ImageButton
            android:id="@+id/btn_social_telegram"
            android:layout_width="@dimen/social_btn_size"
            android:layout_height="@dimen/social_btn_size"
            android:layout_marginBottom="12dp"
            android:background="@drawable/btn_round_social_bg"
            android:contentDescription="Telegram"
            android:padding="10dp"
            android:scaleType="fitCenter"
            android:src="@drawable/telegram" />
        <ImageButton
            android:id="@+id/btn_social_soroush"
            android:layout_width="@dimen/social_btn_size"
            android:layout_height="@dimen/social_btn_size"
            android:layout_marginBottom="12dp"
            android:background="@drawable/btn_round_social_bg"
            android:contentDescription="Instagram"
            android:padding="11dp"
            android:scaleType="fitCenter"
            android:src="@drawable/instagram" />
        <ImageButton
            android:id="@+id/btn_social_aparat"
            android:layout_width="@dimen/social_btn_size"
            android:layout_height="@dimen/social_btn_size"
            android:layout_marginBottom="12dp"
            android:background="@drawable/btn_round_social_bg"
            android:contentDescription="Discord"
            android:padding="10dp"
            android:scaleType="fitCenter"
            android:src="@drawable/discord_logo" />
        <ImageButton
            android:id="@+id/btn_social_website"
            android:layout_width="@dimen/social_btn_size"
            android:layout_height="@dimen/social_btn_size"
            android:background="@drawable/btn_round_social_bg"
            android:contentDescription="Website"
            android:padding="11dp"
            android:scaleType="fitCenter"
            android:src="@drawable/ic_icon_web_1" />
    </LinearLayout>

    <!-- RIGHT SIDE: Coin Shop with icon -->
    <LinearLayout
        android:id="@+id/btn_coin_shop"
        android:layout_width="92dp"
        android:layout_height="92dp"
        android:layout_marginEnd="16dp"
        android:background="@drawable/pill_translucent_bg"
        android:clickable="true"
        android:focusable="true"
        android:gravity="center"
        android:orientation="vertical"
        android:padding="8dp"
        app:layout_constraintBottom_toTopOf="@+id/btn_play"
        app:layout_constraintEnd_toEndOf="parent"
        app:layout_constraintTop_toBottomOf="@+id/btn_settings">
        <TextView
            android:layout_width="wrap_content"
            android:layout_height="wrap_content"
            android:text="🪙"
            android:textSize="30sp" />
        <TextView
            android:layout_width="wrap_content"
            android:layout_height="wrap_content"
            android:fontFamily="@font/montserrat_bold"
            android:text="COIN SHOP"
            android:textColor="#FFD700"
            android:textSize="11sp" />
    </LinearLayout>

    <!-- BOTTOM LEFT: City News with icon -->
    <LinearLayout
        android:id="@+id/card_city_news"
        android:layout_width="0dp"
        android:layout_height="68dp"
        android:layout_marginStart="76dp"
        android:layout_marginEnd="10dp"
        android:layout_marginBottom="16dp"
        android:background="@drawable/pill_translucent_bg"
        android:gravity="center_vertical"
        android:orientation="horizontal"
        android:paddingStart="14dp"
        android:paddingEnd="14dp"
        app:layout_constraintBottom_toBottomOf="parent"
        app:layout_constraintEnd_toStartOf="@+id/card_server_status"
        app:layout_constraintStart_toStartOf="parent">
        <TextView
            android:layout_width="wrap_content"
            android:layout_height="wrap_content"
            android:layout_marginEnd="10dp"
            android:text="📰"
            android:textSize="26sp" />
        <LinearLayout
            android:layout_width="wrap_content"
            android:layout_height="wrap_content"
            android:orientation="vertical">
            <TextView
                android:layout_width="wrap_content"
                android:layout_height="wrap_content"
                android:fontFamily="@font/montserrat_bold"
                android:text="CITY NEWS"
                android:textColor="#FFD700"
                android:textSize="12sp" />
            <TextView
                android:layout_width="wrap_content"
                android:layout_height="wrap_content"
                android:ellipsize="end"
                android:maxLines="2"
                android:text="Welcome to Prime City Roleplay!"
                android:textColor="#FFFFFF"
                android:textSize="12sp" />
        </LinearLayout>
    </LinearLayout>

    <!-- BOTTOM MIDDLE: Server Status with icon -->
    <LinearLayout
        android:id="@+id/card_server_status"
        android:layout_width="180dp"
        android:layout_height="68dp"
        android:layout_marginEnd="10dp"
        android:layout_marginBottom="16dp"
        android:background="@drawable/pill_translucent_bg"
        android:gravity="center_vertical"
        android:orientation="horizontal"
        android:paddingStart="14dp"
        android:paddingEnd="14dp"
        app:layout_constraintBottom_toBottomOf="parent"
        app:layout_constraintEnd_toStartOf="@+id/btn_play">
        <TextView
            android:layout_width="wrap_content"
            android:layout_height="wrap_content"
            android:layout_marginEnd="10dp"
            android:text="📶"
            android:textSize="24sp" />
        <LinearLayout
            android:layout_width="wrap_content"
            android:layout_height="wrap_content"
            android:orientation="vertical">
            <TextView
                android:layout_width="wrap_content"
                android:layout_height="wrap_content"
                android:fontFamily="@font/montserrat_bold"
                android:text="PRIME CITY RP"
                android:textColor="#FFFFFF"
                android:textSize="12sp" />
            <TextView
                android:id="@+id/tv_server_status"
                android:layout_width="wrap_content"
                android:layout_height="wrap_content"
                android:fontFamily="@font/montserrat_bold"
                android:text="● CHECKING..."
                android:textColor="#FFD700"
                android:textSize="11sp" />
        </LinearLayout>
    </LinearLayout>

    <LinearLayout
        android:id="@+id/btn_play"
        android:layout_width="160dp"
        android:layout_height="68dp"
        android:layout_marginEnd="16dp"
        android:layout_marginBottom="16dp"
        android:background="@drawable/btn_amber_selector"
        android:clickable="true"
        android:contentDescription="@string/desc_play"
        android:focusable="true"
        android:gravity="center"
        android:orientation="horizontal"
        app:layout_constraintBottom_toBottomOf="parent"
        app:layout_constraintEnd_toEndOf="parent">
        <ImageView
            android:layout_width="22dp"
            android:layout_height="22dp"
            android:layout_marginEnd="8dp"
            android:src="@drawable/ic_play_arrow" />
        <TextView
            android:layout_width="wrap_content"
            android:layout_height="wrap_content"
            android:fontFamily="@font/montserrat_bold"
            android:text="@string/home_play"
            android:textColor="#000000"
            android:textSize="17sp" />
    </LinearLayout>

    <FrameLayout
        android:id="@+id/fragment_place"
        android:layout_width="match_parent"
        android:layout_height="match_parent"
        android:visibility="gone" />
</androidx.constraintlayout.widget.ConstraintLayout>
