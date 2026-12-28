/*
 * This file is part of ViaAprilFools - https://github.com/ViaVersion/ViaAprilFools
 * Copyright (C) 2021-2027 the original authors
 *                         - RK_01/RaphiMC
 *                         - Florian Reuth <git@florianreuth.de>
 * Copyright (C) 2023-2027 ViaVersion and contributors
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with this program.  If not, see <http://www.gnu.org/licenses/>.
 */
package com.viaversion.viaaprilfools.protocol.s3d_sharewaretov1_14.rewriter;

import com.viaversion.viaaprilfools.protocol.s3d_sharewaretov1_14.Protocol3D_SharewareTo1_14;
import com.viaversion.viaaprilfools.protocol.s3d_sharewaretov1_14.packet.ClientboundPackets3D_Shareware;
import com.viaversion.viaversion.api.connection.UserConnection;
import com.viaversion.viaversion.api.minecraft.entitydata.EntityData;
import com.viaversion.viaversion.api.rewriter.RewriterBase;
import com.viaversion.viaversion.api.type.Types;
import com.viaversion.viaversion.api.type.types.version.Types1_14;
import java.util.List;

public class EntityPacketRewriter3D_Shareware extends RewriterBase<Protocol3D_SharewareTo1_14> {

    public EntityPacketRewriter3D_Shareware(Protocol3D_SharewareTo1_14 protocol) {
        super(protocol);
    }

    @Override
    public void registerPackets() {
        this.protocol.registerClientbound(ClientboundPackets3D_Shareware.ADD_MOB, wrapper -> {
            wrapper.passthrough(Types.VAR_INT); // 0 - Entity ID
            wrapper.passthrough(Types.UUID); // 1 - Entity UUID
            wrapper.passthrough(Types.VAR_INT); // 2 - Entity Type
            wrapper.passthrough(Types.DOUBLE); // 3 - X
            wrapper.passthrough(Types.DOUBLE); // 4 - Y
            wrapper.passthrough(Types.DOUBLE); // 5 - Z
            wrapper.passthrough(Types.BYTE); // 6 - Yaw
            wrapper.passthrough(Types.BYTE); // 7 - Pitch
            wrapper.passthrough(Types.BYTE); // 8 - Head Pitch
            wrapper.passthrough(Types.SHORT); // 9 - Velocity X
            wrapper.passthrough(Types.SHORT); // 10 - Velocity Y
            wrapper.passthrough(Types.SHORT); // 11 - Velocity Z
            final List<EntityData> entityData = wrapper.passthrough(Types1_14.ENTITY_DATA_LIST); // 12 - Entity data

            handleEntityData(wrapper.user(), entityData);
        });
        this.protocol.registerClientbound(ClientboundPackets3D_Shareware.ADD_PLAYER, wrapper -> {
            wrapper.passthrough(Types.VAR_INT); // 0 - Entity ID
            wrapper.passthrough(Types.UUID); // 1 - Player UUID
            wrapper.passthrough(Types.DOUBLE); // 2 - X
            wrapper.passthrough(Types.DOUBLE); // 3 - Y
            wrapper.passthrough(Types.DOUBLE); // 4 - Z
            wrapper.passthrough(Types.BYTE); // 5 - Yaw
            wrapper.passthrough(Types.BYTE); // 6 - Pitch
            final List<EntityData> entityData = wrapper.passthrough(Types1_14.ENTITY_DATA_LIST); // 7 - Entity data

            handleEntityData(wrapper.user(), entityData);
        });
        this.protocol.registerClientbound(ClientboundPackets3D_Shareware.SET_ENTITY_DATA, wrapper -> {
            wrapper.passthrough(Types.VAR_INT); // 0 - Entity ID
            final List<EntityData> entityData = wrapper.passthrough(Types1_14.ENTITY_DATA_LIST);

            handleEntityData(wrapper.user(), entityData);
        });
    }

    public void handleEntityData(final UserConnection user, final List<EntityData> entityDataList) {
        for (EntityData entityData : entityDataList) {
            if (entityData.dataType() == Types1_14.ENTITY_DATA_TYPES.itemType) {
                entityData.setValue(this.protocol.getItemRewriter().handleItemToClient(user, entityData.value()));
            }
        }
    }

}
