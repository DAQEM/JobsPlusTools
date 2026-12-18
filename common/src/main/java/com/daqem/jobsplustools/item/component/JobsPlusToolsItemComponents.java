package com.daqem.jobsplustools.item.component;

public interface JobsPlusToolsItemComponents {

    ItemComponentType<ModeItemComponent> MODE_ITEM_COMPONENT = new ItemComponentType<>("mode", ModeItemComponent.CODEC);
    ItemComponentType<ExperienceItemComponent> EXPERIENCE_ITEM_COMPONENT = new ItemComponentType<>("experience", ExperienceItemComponent.CODEC);
    ItemComponentType<PotionStorageItemComponent> POTION_STORAGE_ITEM_COMPONENT = new ItemComponentType<>("potion_storage", PotionStorageItemComponent.CODEC);
}
