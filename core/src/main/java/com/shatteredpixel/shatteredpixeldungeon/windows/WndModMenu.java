/*
 * Pixel Dungeon
 * Copyright (C) 2012-2015 Oleg Dolya
 *
 * Shattered Pixel Dungeon
 * Copyright (C) 2014-2026 Evan Debenham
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
 * along with this program.  If not, see <http://www.gnu.org/licenses/>
 */

package com.shatteredpixel.shatteredpixeldungeon.windows;

import com.shatteredpixel.shatteredpixeldungeon.Challenges;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.MODSettings;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.MerchantPouch;
import com.shatteredpixel.shatteredpixeldungeon.items.Shovel;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.scenes.PixelScene;
import com.shatteredpixel.shatteredpixeldungeon.ui.OptionSlider;
import com.shatteredpixel.shatteredpixeldungeon.ui.RenderedTextBlock;
import com.shatteredpixel.shatteredpixeldungeon.ui.Window;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;

/** 从暂停菜单进入的 MOD 主菜单，三个入口分别对应三个子菜单。 */
public class WndModMenu extends WndOptions {

	public WndModMenu() {
		super(
				Messages.get(WndModMenu.class, "title"),
				Messages.get(WndModMenu.class, "message"),
				Messages.get(WndModMenu.class, "opt_stats"),
				Messages.get(WndModMenu.class, "opt_items"),
				Messages.get(WndModMenu.class, "opt_continue")
		);
	}

	@Override
	protected void onSelect( int index ) {
		switch (index) {
			case 0:
				GameScene.show( new WndModStats() );
				break;
			case 1:
				GameScene.show( new WndModItems() );
				break;
			case 2:
				GameScene.show( new WndModContinue() );
				break;
		}
	}

	/** 子菜单一：HP 上限、自然回血、移动速度、攻击速度 */
	private static class WndModStats extends Window {

		private static final int WIDTH       = 120;
		private static final int TITLE_H     = 16;
		private static final int SLIDER_H    = 21;
		private static final int GAP         = 2;

		public WndModStats() {
			super();

			RenderedTextBlock title = PixelScene.renderTextBlock(
					Messages.get(WndModMenu.class, "stats_title"), 9 );
			title.hardlight( TITLE_COLOR );
			title.maxWidth( WIDTH );
			title.setPos( (WIDTH - title.width()) / 2, GAP );
			PixelScene.align( title );
			add( title );

			float pos = TITLE_H + GAP;

			String x1 = Messages.get(WndModMenu.class, "stats_1x");
			String x5 = Messages.get(WndModMenu.class, "stats_5x");
			String off = Messages.get(WndModMenu.class, "stats_off");

			OptionSlider hp = new OptionSlider(
					Messages.get(WndModMenu.class, "stats_hp"), x1, x5, 1, 5 ) {
				@Override
				protected void onChange() {
					MODSettings.hpMultiplier( getSelectedValue() );
					if (Dungeon.hero != null) Dungeon.hero.updateHT( true );
				}
			};
			hp.setSelectedValue( MODSettings.hpMultiplier() );
			hp.setRect( 0, pos, WIDTH, SLIDER_H );
			add( hp );
			pos = hp.bottom() + GAP;

			OptionSlider regen = new OptionSlider(
					Messages.get(WndModMenu.class, "stats_regen"), off, x5, 0, 5 ) {
				@Override
				protected void onChange() {
					MODSettings.regenSpeed( getSelectedValue() );
				}
			};
			regen.setSelectedValue( MODSettings.regenSpeed() );
			regen.setRect( 0, pos, WIDTH, SLIDER_H );
			add( regen );
			pos = regen.bottom() + GAP;

			OptionSlider move = new OptionSlider(
					Messages.get(WndModMenu.class, "stats_move"), x1, x5, 1, 5 ) {
				@Override
				protected void onChange() {
					MODSettings.moveSpeed( getSelectedValue() );
				}
			};
			move.setSelectedValue( MODSettings.moveSpeed() );
			move.setRect( 0, pos, WIDTH, SLIDER_H );
			add( move );
			pos = move.bottom() + GAP;

			OptionSlider attack = new OptionSlider(
					Messages.get(WndModMenu.class, "stats_attack"), x1, x5, 1, 5 ) {
				@Override
				protected void onChange() {
					MODSettings.attackSpeed( getSelectedValue() );
				}
			};
			attack.setSelectedValue( MODSettings.attackSpeed() );
			attack.setRect( 0, pos, WIDTH, SLIDER_H );
			add( attack );
			pos = attack.bottom() + GAP;

			resize( WIDTH, (int)(pos - GAP) );
		}
	}

	/** 子菜单二：把钱袋 / 铲子加进背包 */
	private static class WndModItems extends WndOptions {

		public WndModItems() {
			super(
					Messages.get(WndModMenu.class, "items_title"),
					Messages.get(WndModMenu.class, "items_msg"),
					Messages.get(WndModMenu.class, "items_pouch"),
					Messages.get(WndModMenu.class, "items_shovel")
			);
		}

		@Override
		protected void onSelect( int index ) {
			if (Dungeon.hero == null) return;
			boolean owned = index == 0
					? Dungeon.hero.belongings.getItem( MerchantPouch.class ) != null
					: Dungeon.hero.belongings.getItem( Shovel.class ) != null;
			if (owned) {
				GLog.w( Messages.get(WndModMenu.class, "items_already") );
				return;
			}
			Item item = index == 0 ? new MerchantPouch() : new Shovel();
			if (Challenges.isItemBlocked( item )) {
				GLog.w( Messages.get(WndModMenu.class, "items_blocked") );
				return;
			}
			if (!item.collect()) {
				Dungeon.level.drop( item, Dungeon.hero.pos );
			}
			Item.updateQuickslot();
			GLog.i( Messages.get(WndModMenu.class, "items_given", item.title()) );
		}
	}

	/** 子菜单三：开启 / 关闭失败画面的继续按钮 */
	private static class WndModContinue extends WndOptions {

		public WndModContinue() {
			super(
					Messages.get(WndModMenu.class, "continue_title"),
					Messages.get(WndModMenu.class,
							MODSettings.continueButton() ? "continue_msg_on" : "continue_msg_off"),
					Messages.get(WndModMenu.class, "continue_on"),
					Messages.get(WndModMenu.class, "continue_off")
			);
		}

		@Override
		protected void onSelect( int index ) {
			boolean on = index == 0;
			MODSettings.continueButton( on );
			GLog.i( Messages.get(WndModMenu.class,
					on ? "continue_set_on" : "continue_set_off") );
		}
	}
}
