package net.minecraftforge.client;
public interface IItemRenderer extends ItemRenderCallbacks {
    enum ItemRenderType { ENTITY, EQUIPPED, INVENTORY, FIRST_PERSON_MAP }
    enum ItemRendererHelper { ENTITY_ROTATION, ENTITY_BOBBING, EQUIPPED_BLOCK, BLOCK_3D, INVENTORY_BLOCK }
}
