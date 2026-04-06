package com.app.eveninglive.emoji;

import com.app.eveninglive.databinding.ItemEmojiGridBinding;
import com.app.eveninglive.modelclass.GiftRoot;

public interface OnEmojiSelectLister {
    void onEmojiSelect(ItemEmojiGridBinding binding, GiftRoot.GiftItem giftRootDummy);
}
